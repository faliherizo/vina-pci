import type { AnalytiqueGateway } from "../analytique/application/port/AnalytiqueGateway";
import type {
  ComparaisonCourbes, Courbe, DemandeComparaisonCourbes, DemandeCourbe, DemandeExportCas, DemandeResultat, DemandeVentilation, Exercice, Indicateur, InstallationAnalytique,
  LigneVentilee, NomDenominateur, NouvelIndicateur, ParametresAnalytique, PeriodeFinanciere, ResultatIndicateur, ResultatVentile,
  SaisieExercice, SaisieFormule, VentilationParPeriode,
} from "../analytique/domaine/modele/Analytique";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { FichierTelecharge } from "../commun/domaine/modele/FichierTelecharge";

export const PARAMETRES_ANALYTIQUE_VIDES: ParametresAnalytique = { programmes: [], etats: [], typesExposition: [] };

function refus(champ: string, code: string): Promise<never> {
  return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ, code }]));
}

function formule(saisie: SaisieFormule): Indicateur["formule"] {
  return { programmeId: saisie.programmeId, etats: saisie.etats, denominateur: saisie.denominateur as NomDenominateur,
    typeExpositionId: saisie.typeExpositionId === "" ? null : saisie.typeExpositionId, multiplicateur: Number(saisie.multiplicateur) };
}

/** Lendemain d'une date ISO (calendrier UTC, sans fuseau). */
function lendemain(jour: string): string {
  const date = new Date(`${jour}T00:00:00Z`);
  date.setUTCDate(date.getUTCDate() + 1);
  return date.toISOString().slice(0, 10);
}

/** Première période fautive d'un exercice saisi (mêmes champs et codes que l'API), ou `null`. */
function fauteExercice(saisie: SaisieExercice): { readonly champ: string; readonly code: string } | null {
  if (saisie.nom === "") return { champ: "nom", code: "analytique.exercice.nom-invalide" };
  const vide = saisie.periodes.findIndex((periode) => periode.debut === "" || periode.fin === "");
  if (vide >= 0) return { champ: `periodes[${String(vide)}].debut`, code: "analytique.exercice.debut-requis" };
  const rompue = saisie.periodes.findIndex((periode, rang) => rang > 0 && periode.debut !== lendemain(saisie.periodes[rang - 1]?.fin ?? ""));
  return rompue < 0 ? null : { champ: `periodes[${String(rompue)}].debut`, code: "analytique.exercice.periodes-non-contigues" };
}

/** Doublure en mémoire : mêmes refus par champ que l'API, résultat et courbe fixés par le test, exports mémorisés. */
export class AnalytiqueMemoire implements AnalytiqueGateway {
  indicateurs: Indicateur[] = [];
  installations: InstallationAnalytique[] = [];
  resultat: Omit<ResultatIndicateur, "indicateur" | "installationId" | "debut" | "fin"> = { numerateur: 0, denominateur: 0, valeur: null };
  courbe: Courbe = { programmeId: "", granularite: "JOUR", points: [], ventilation: [] };
  /** Courbe propre à un programme (comparaison, A.7.4) ; à défaut, la courbe commune. */
  courbesParProgramme: Readonly<Record<string, Courbe>> = {};
  /** Courbes comparées rendues par le serveur (ST-35) ; le mode est celui de la demande. */
  comparaison: ComparaisonCourbes = { programmeId: "", mode: "ANNEE_PRECEDENTE", granularite: "JOUR", series: [] };
  readonly comparaisons: DemandeComparaisonCourbes[] = [];
  readonly exports: (DemandeExportCas | { readonly demande: DemandeResultat; readonly format: string })[] = [];
  lignes: LigneVentilee[] = [];
  nonAttribues = 0;
  /** Lignes de chaque période d'un croisement (ST-27), par rang ; une période absente n'a aucune ligne. */
  lignesParPeriode: LigneVentilee[][] = [];
  /** Vrai : l'axe médecin est refusé (403), comme pour une personne sans `analytique.ventiler-medecin`. */
  refuserMedecin = false;
  exercices: Exercice[] = [];
  proposition: PeriodeFinanciere[] = [];
  /** Vrai : la lecture du calendrier échoue (service indisponible). */
  calendrierIndisponible = false;
  readonly strategies: string[] = [];
  readonly ventilations: DemandeVentilation[] = [];
  /** Âges de début des tranches du tenant (ST-36 b). */
  tranchesAge: number[] = [];
  private compteur = 0;

  constructor(public parametres: ParametresAnalytique = PARAMETRES_ANALYTIQUE_VIDES) {}

  listerIndicateurs(): Promise<readonly Indicateur[]> {
    return Promise.resolve([...this.indicateurs]);
  }

  creer(nouvel: NouvelIndicateur): Promise<string> {
    if (nouvel.code === "") return refus("code", "analytique.indicateur.code-invalide");
    if (nouvel.formule.programmeId === "") return refus("programmeId", "analytique.formule.programme-inconnu");
    this.compteur += 1;
    const id = `ind-${String(this.compteur)}`;
    this.indicateurs = [...this.indicateurs, { id, code: nouvel.code, libelles: { "fr-CA": nouvel.libelleFr }, formule: formule(nouvel.formule),
      version: 1 }];
    return Promise.resolve(id);
  }

  reviser(indicateur: string, saisie: SaisieFormule): Promise<void> {
    if (saisie.denominateur === "") return refus("denominateur", "analytique.formule.denominateur-inconnu");
    this.indicateurs = this.indicateurs.map((candidat) => (candidat.id === indicateur
      ? { ...candidat, formule: formule(saisie), version: candidat.version + 1 } : candidat));
    return Promise.resolve();
  }

  calculer(demande: DemandeResultat): Promise<ResultatIndicateur> {
    if (demande.installationId === "") return refus("installationId", "analytique.installation.requise");
    const indicateur = this.indicateurs.find((candidat) => candidat.id === demande.indicateurId);
    if (indicateur === undefined) return Promise.reject(new ErreurApi(404, "analytique.indicateur.introuvable"));
    return Promise.resolve({ ...this.resultat, indicateur, installationId: demande.installationId, debut: demande.debut, fin: demande.fin });
  }

  exporterResultat(demande: DemandeResultat, format: string): Promise<FichierTelecharge> {
    this.exports.push({ demande, format });
    return Promise.resolve({ nom: `indicateur.${format.toLowerCase()}`, contenu: new Blob(["resultat"]) });
  }

  calculerCourbe(demande: DemandeCourbe): Promise<Courbe> {
    if (demande.programmeId === "") return refus("programmeId", "analytique.courbe.programme-requis");
    return Promise.resolve(this.courbesParProgramme[demande.programmeId] ?? this.courbe);
  }

  /** Même refus par champ que l'API pour moins de deux installations à comparer. */
  comparerCourbes(demande: DemandeComparaisonCourbes): Promise<ComparaisonCourbes> {
    this.comparaisons.push(demande);
    if (demande.mode === "INSTALLATIONS" && demande.installations.length < 2) {
      return refus("installationId", "analytique.comparaison.installations-nombre");
    }
    return Promise.resolve({ ...this.comparaison, mode: demande.mode });
  }

  exporterCas(demande: DemandeExportCas): Promise<FichierTelecharge> {
    if (demande.nominatif && demande.motif.trim() === "") return refus("motif", "analytique.export.motif-requis");
    this.exports.push(demande);
    return Promise.resolve({ nom: `cas.${demande.format.toLowerCase()}`, contenu: new Blob(["cas"]) });
  }

  lireParametres(): Promise<ParametresAnalytique> {
    return Promise.resolve(this.parametres);
  }

  listerInstallations(): Promise<readonly InstallationAnalytique[]> {
    return Promise.resolve([...this.installations]);
  }

  async ventiler(demande: DemandeVentilation): Promise<ResultatVentile> {
    if (demande.axe === "MEDECIN" && this.refuserMedecin) throw new ErreurApi(403, "commun.securite.acces-refuse");
    if (demande.axe === "PERIODE_FINANCIERE" && demande.exerciceId === "") return refus("exerciceId", "analytique.ventilation.exercice-requis");
    this.ventilations.push(demande);
    const portee = demande.axe === "MISSION" && demande.installationId === "";
    const global = await this.calculer(portee ? { ...demande, installationId: "toute-la-portee" } : demande);
    return { global: portee ? { ...global, installationId: null } : global, axe: demande.axe, lignes: [...this.lignes],
      nonAttribues: this.nonAttribues };
  }

  async ventilerParPeriode(demande: DemandeVentilation): Promise<VentilationParPeriode> {
    if (demande.axe === "PERIODE_FINANCIERE") return refus("axe", "analytique.ventilation.croisement-identique");
    if (demande.exerciceId === "") return refus("exerciceId", "analytique.ventilation.exercice-requis");
    const exercice = this.exercices.find((candidat) => candidat.id === demande.exerciceId);
    if (exercice === undefined) throw new ErreurApi(404, "analytique.exercice.introuvable");
    const exerciceVentile = await this.ventiler(demande);
    return { exercice: exerciceVentile, periodes: exercice.periodes.map((periode, rang) => ({ periode,
      ventilation: { ...exerciceVentile, lignes: [...(this.lignesParPeriode[rang] ?? [])], nonAttribues: 0 } })) };
  }

  listerExercices(): Promise<readonly Exercice[]> {
    if (this.calendrierIndisponible) return Promise.reject(new ErreurApi(503, "commun.erreur-interne"));
    return Promise.resolve([...this.exercices]);
  }

  definirExercice(saisie: SaisieExercice): Promise<string> {
    const faute = fauteExercice(saisie);
    if (faute !== null) return refus(faute.champ, faute.code);
    const existant = this.exercices.find((exercice) => exercice.nom === saisie.nom);
    this.compteur += 1;
    const id = existant?.id ?? `exe-${String(this.compteur)}`;
    const exercice = { id, nom: saisie.nom, periodes: saisie.periodes.map((periode, rang) => ({ numero: rang + 1, ...periode })) };
    this.exercices = [...this.exercices.filter((candidat) => candidat.id !== id), exercice];
    return Promise.resolve(id);
  }

  genererPeriodes(strategie: string, debut: string): Promise<readonly PeriodeFinanciere[]> {
    if (debut === "") return refus("debut", "analytique.exercice.debut-requis");
    this.strategies.push(strategie);
    return Promise.resolve([...this.proposition]);
  }

  lireTranchesAge(): Promise<readonly number[]> {
    return Promise.resolve([...this.tranchesAge]);
  }

  /** Mêmes refus que l'API : 1 à 12 âges de 0 à 150, strictement croissants. */
  definirTranchesAge(bornes: readonly number[]): Promise<void> {
    const croissantes = bornes.every((borne, rang) => rang === 0 || borne > (bornes[rang - 1] ?? 0));
    if (bornes.length === 0 || bornes.length > 12 || !croissantes || bornes.some((borne) => borne > 150)) {
      return refus("bornes", "analytique.tranches-age.bornes-invalides");
    }
    this.tranchesAge = [...bornes];
    return Promise.resolve();
  }
}
