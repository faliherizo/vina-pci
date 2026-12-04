import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import { TAILLE_PAGE } from "../commun/domaine/regle/pagination";
import type { PatientGateway } from "../patient/application/port/PatientGateway";
import type {
  CriteresRecherche, FichePatient, FusionDossiers, IdentifiantRecherche, LibellesType, PagePatients, ParametresPatient, TypeRecherchable,
} from "../patient/domaine/modele/Patient";

/** Doublure en mémoire du port ; même contrat observable que l'adaptateur HTTP (contratPatientGateway). */
function normaliser(texte: string): string {
  return texte.trim().normalize("NFD").replace(/\p{M}/gu, "").toUpperCase();
}

export class PatientMemoire implements PatientGateway {
  readonly demasquages: { patient: string; identifiant: string; motif: string }[] = [];
  parametres: ParametresPatient = { catalogueSexesId: null, catalogues: [], sexes: [] };
  /** Code de chaque type d'identifiant (par identifiant de type) et types actifs proposés à la recherche (EF-025). */
  codesTypes: Readonly<Record<string, string>> = {};
  recherchables: readonly TypeRecherchable[] = [];
  /** Fusions du tenant (ST-38) ; une défusion réussie la rend inactive et trace le motif. */
  fusionsDossiers: FusionDossiers[] = [];

  constructor(
    private readonly fiches: readonly FichePatient[],
    private readonly valeurs: Readonly<Record<string, string>> = {},
    private readonly types: readonly LibellesType[] = [],
  ) {}

  rechercher(criteres: CriteresRecherche): Promise<PagePatients> {
    // Comme le serveur (ADR 0040) : nom complet, sans égard aux accents ni à la casse ; jamais un fragment.
    const nom = normaliser(criteres.nom);
    const trouves = this.fiches.filter((fiche) => normaliser(fiche.nom) === nom);
    return Promise.resolve({ elements: trouves, page: criteres.page, totalPages: Math.ceil(trouves.length / TAILLE_PAGE) });
  }

  rechercherParIdentifiant(identifiant: IdentifiantRecherche, page: number): Promise<PagePatients> {
    const valeur = identifiant.valeur.trim();
    const trouves = this.fiches.filter((fiche) => fiche.identifiants.some((porte) =>
      this.codesTypes[porte.typeIdentifiantId] === identifiant.codeType && this.valeurs[porte.id] === valeur));
    return Promise.resolve({ elements: trouves, page, totalPages: Math.ceil(trouves.length / TAILLE_PAGE) });
  }

  typesRecherchables(): Promise<readonly TypeRecherchable[]> {
    return Promise.resolve(this.recherchables);
  }

  consulter(id: string): Promise<FichePatient> {
    const fiche = this.fiches.find((candidate) => candidate.id === id);
    return fiche === undefined ? Promise.reject(new ErreurApi(404, "patient.introuvable")) : Promise.resolve(fiche);
  }

  libellesTypes(): Promise<readonly LibellesType[]> {
    return Promise.resolve(this.types);
  }

  demasquer(patient: string, identifiant: string, motif: string): Promise<string> {
    if (motif.trim().length === 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "motif", code: "patient.demasquage.motif-requis" }]));
    const valeur = this.valeurs[identifiant];
    if (valeur === undefined) return Promise.reject(new ErreurApi(404, "patient.introuvable"));
    this.demasquages.push({ patient, identifiant, motif });
    return Promise.resolve(valeur);
  }

  lireParametres(): Promise<ParametresPatient> {
    return Promise.resolve(this.parametres);
  }

  designer(catalogueSexes: string | null): Promise<void> {
    if (catalogueSexes !== null && !this.parametres.catalogues.some((catalogue) => catalogue.id === catalogueSexes)) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "catalogueId", code: "referentiel.designation.catalogue-inconnu" }]));
    }
    this.parametres = { ...this.parametres, catalogueSexesId: catalogueSexes };
    return Promise.resolve();
  }

  fusions(patient: string): Promise<readonly FusionDossiers[]> {
    return Promise.resolve(this.fusionsDossiers.filter((fusion) => fusion.survivantId === patient || fusion.absorbeId === patient));
  }

  defusionner(patient: string, fusion: string, motif: string): Promise<void> {
    const longueur = motif.trim().length;
    if (longueur < 5 || longueur > 500) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "motif", code: "patient.fusion.motif-invalide" }]));
    }
    const rang = this.fusionsDossiers.findIndex((candidate) => candidate.id === fusion
      && (candidate.survivantId === patient || candidate.absorbeId === patient));
    const cible = this.fusionsDossiers[rang];
    if (cible === undefined) return Promise.reject(new ErreurApi(404, "patient.fusion.introuvable"));
    if (!cible.active) return Promise.reject(new ErreurApi(409, "patient.fusion.deja-defaite"));
    this.fusionsDossiers[rang] = { ...cible, active: false, defusion: { par: "pilote", le: "2026-11-03T09:00:00Z", motif: motif.trim() } };
    return Promise.resolve();
  }
}
