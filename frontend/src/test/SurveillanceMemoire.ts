import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import { TAILLE_PAGE } from "../commun/domaine/regle/pagination";
import type { SurveillanceGateway } from "../surveillance/application/port/SurveillanceGateway";
import type {
  AcquisitionCas,
  Cas, ChoixDecision, Critere, DecisionCas, Definition, DetailCas, InstallationCas, NouvelleDefinition, PageCas,
  JeuReference, ParametresSurveillance, SaisieCas, Simulation, Transition,
} from "../surveillance/domaine/modele/Surveillance";

export const WORKFLOW_VIDE = { catalogueEtatsId: null, catalogueMotifsId: null, etatInitialId: null, transitions: [] };

export const PARAMETRES_SANS_DESIGNATION: ParametresSurveillance = { catalogueProgrammesId: null, workflow: WORKFLOW_VIDE,
  catalogues: [], programmes: [], organismes: [], specimens: [], etats: [], motifs: [] };

function refus(erreurs: readonly { readonly champ: string; readonly code: string }[]): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
}

/** Champs vides d'une saisie, refusés comme par l'API. */
function champsManquants(saisie: Readonly<Record<string, string>>, codes: Readonly<Record<string, string>>) {
  return Object.entries(codes).filter(([champ]) => saisie[champ] === "").map(([champ, code]) => ({ champ, code }));
}

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, auto-approbation simulée par l'auteur « moi »). */
export class SurveillanceMemoire implements SurveillanceGateway {
  definitions: Definition[] = [];
  cas: Cas[] = [];
  /** Dossiers absorbés réunis à un survivant (vue consolidée, ST-38 b). */
  dossiersReunis: Readonly<Record<string, readonly string[]>> = {};
  decisions = new Map<string, DecisionCas[]>();
  installations: InstallationCas[] = [];
  seuil: number | null = null;
  /** Jeu de référence livré (ST-31) ; `null` : aucun. */
  jeuReference: JeuReference | null = null;
  importations = 0;
  simulation: Simulation = { resultatsEvalues: 0, candidats: 0, estTronquee: false };
  private compteur = 0;

  constructor(public parametres: ParametresSurveillance = PARAMETRES_SANS_DESIGNATION) {}

  listerDefinitions(): Promise<readonly Definition[]> {
    return Promise.resolve([...this.definitions]);
  }

  creerDefinition(nouvelle: NouvelleDefinition): Promise<string> {
    if (nouvelle.programmeId === "") {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide",
        [{ champ: "programmeId", code: "surveillance.definition.programme-inconnu" }]));
    }
    this.compteur += 1;
    const id = `d-${String(this.compteur)}`;
    this.definitions.push({ id, code: nouvelle.code, libelles: { "fr-CA": nouvelle.libelle }, programmeId: nouvelle.programmeId,
      versions: [] });
    return Promise.resolve(id);
  }

  rediger(definition: string, criteres: readonly Critere[]): Promise<number> {
    if (criteres.length === 0) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide",
        [{ champ: "criteres", code: "surveillance.criteres.nombre-invalide" }]));
    }
    let numero = 0;
    this.modifier(definition, (cible) => {
      const publiees = cible.versions.filter((version) => version.effetDu !== null);
      numero = publiees.length + 1;
      return [...publiees, { numero, criteres, auteur: "moi", effetDu: null, approbateur: null }];
    });
    return Promise.resolve(numero);
  }

  publier(definition: string, effetDu: string): Promise<void> {
    this.modifier(definition, (cible) => cible.versions.map((version) => (version.effetDu === null
      ? { ...version, effetDu: effetDu === "" ? "2026-11-11" : effetDu, approbateur: "autre" } : version)));
    return Promise.resolve();
  }

  simuler(): Promise<Simulation> {
    return Promise.resolve(this.simulation);
  }

  lireSeuilNosocomial(): Promise<number | null> {
    return Promise.resolve(this.seuil);
  }

  definirSeuilNosocomial(heures: string): Promise<void> {
    const valeur = heures === "" ? null : Number(heures);
    if (valeur !== null && (valeur < 1 || valeur > 720)) {
      return refus([{ champ: "seuilNosocomialHeures", code: "surveillance.parametres.seuil-invalide" }]);
    }
    this.seuil = valeur;
    return Promise.resolve();
  }

  lireParametres(): Promise<ParametresSurveillance> {
    return Promise.resolve(this.parametres);
  }

  designer(catalogueProgrammes: string | null): Promise<void> {
    this.parametres = { ...this.parametres, catalogueProgrammesId: catalogueProgrammes };
    return Promise.resolve();
  }

  designerCataloguesWorkflow(etats: string | null, motifs: string | null): Promise<void> {
    const conserve = etats === this.parametres.workflow.catalogueEtatsId;
    this.parametres = { ...this.parametres, workflow: { catalogueEtatsId: etats, catalogueMotifsId: motifs,
      etatInitialId: conserve ? this.parametres.workflow.etatInitialId : null,
      transitions: conserve ? this.parametres.workflow.transitions : [] } };
    return Promise.resolve();
  }

  definirRegles(etatInitial: string, transitions: readonly Transition[]): Promise<void> {
    if (etatInitial === "") return refus([{ champ: "etatInitialId", code: "surveillance.workflow.etat-initial-requis" }]);
    this.parametres = { ...this.parametres, workflow: { ...this.parametres.workflow, etatInitialId: etatInitial, transitions } };
    return Promise.resolve();
  }

  listerCas(page: number, patient: string | null, acquisition: AcquisitionCas | null = null): Promise<PageCas> {
    const dossiers = patient === null ? [] : [patient, ...(this.dossiersReunis[patient] ?? [])];
    const retenus = this.cas.filter((cas) => (patient === null || dossiers.includes(cas.patientId))
      && (acquisition === null || cas.acquisition === acquisition));
    return Promise.resolve({ elements: retenus.slice((page - 1) * TAILLE_PAGE, page * TAILLE_PAGE), page,
      totalPages: Math.ceil(retenus.length / TAILLE_PAGE), total: retenus.length });
  }

  lireCas(id: string): Promise<DetailCas> {
    const cas = this.cas.find((candidat) => candidat.id === id);
    if (cas === undefined) return Promise.reject(new ErreurApi(404, "surveillance.cas.introuvable"));
    return Promise.resolve({ cas, decisions: this.decisions.get(id) ?? [] });
  }

  declarerCas(patient: string, saisie: SaisieCas): Promise<string> {
    const erreurs = champsManquants({ ...saisie }, { programmeId: "surveillance.cas.programme-requis",
      installationId: "surveillance.cas.installation-requise", debut: "surveillance.cas.debut-requis" });
    if (erreurs.length > 0) return refus(erreurs);
    this.compteur += 1;
    const id = `c-${String(this.compteur)}`;
    this.cas.push({ id, patientId: patient, ...saisie, signaleLe: "2026-11-11T14:00:00Z",
      origine: { nature: "declaration", auteur: "moi" }, etatId: null, version: 0, acquisition: "INDETERMINEE" });
    return Promise.resolve(id);
  }

  corrigerCas(id: string, version: number, saisie: SaisieCas): Promise<void> {
    return this.ecrire(id, version, (cas) => ({ ...cas, ...saisie, version: cas.version + 1 }));
  }

  deciderCas(id: string, version: number, choix: ChoixDecision): Promise<void> {
    const erreurs = champsManquants({ ...choix }, { etatId: "surveillance.cas.etat-requis", motifId: "surveillance.cas.motif-requis" });
    if (erreurs.length > 0) return refus(erreurs);
    return this.ecrire(id, version, (cas) => {
      const depart = cas.etatId ?? this.parametres.workflow.etatInitialId ?? "";
      this.decisions.set(id, [...(this.decisions.get(id) ?? []), { id: `${id}-d${String(cas.version + 1)}`, departId: depart,
        arriveeId: choix.etatId, motifId: choix.motifId, auteur: "moi", decideLe: "2026-11-11T15:00:00Z", numeroVersion: null }]);
      return { ...cas, etatId: choix.etatId, version: cas.version + 1 };
    });
  }

  lireJeuReference(): Promise<JeuReference | null> {
    return Promise.resolve(this.jeuReference);
  }

  /** Comme l'API : les définitions nouvelles et modifiées deviennent à jour. */
  importerJeuReference(): Promise<number> {
    const jeu = this.jeuReference;
    if (jeu === null) return Promise.reject(new ErreurApi(404, "surveillance.jeu-reference.absent", []));
    const importables = jeu.definitions.filter((definition) => definition.etat === "NOUVELLE" || definition.etat === "MODIFIEE");
    this.jeuReference = { ...jeu, definitions: jeu.definitions.map((definition) => importables.includes(definition)
      ? { ...definition, etat: "A_JOUR" } : definition) };
    this.importations += 1;
    return Promise.resolve(importables.length);
  }

  listerInstallations(): Promise<readonly InstallationCas[]> {
    return Promise.resolve([...this.installations]);
  }

  /** Écriture sur la version lue : une version périmée est refusée (409), comme le verrou de l'API. */
  private ecrire(id: string, version: number, appliquer: (cas: Cas) => Cas): Promise<void> {
    const cas = this.cas.find((candidat) => candidat.id === id);
    if (cas === undefined) return Promise.reject(new ErreurApi(404, "surveillance.cas.introuvable"));
    if (cas.version !== version) return Promise.reject(new ErreurApi(409, "surveillance.cas.version-perimee"));
    this.cas = this.cas.map((candidat) => (candidat.id === id ? appliquer(candidat) : candidat));
    return Promise.resolve();
  }

  private modifier(id: string, versions: (cible: Definition) => Definition["versions"]): void {
    this.definitions = this.definitions.map((existante) => (existante.id === id ? { ...existante, versions: versions(existante) }
      : existante));
  }
}
