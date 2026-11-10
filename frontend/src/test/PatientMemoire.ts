import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { PatientGateway } from "../patient/application/port/PatientGateway";
import type { CriteresRecherche, FichePatient, LibellesType, PagePatients } from "../patient/domaine/modele/Patient";

/** Doublure en mémoire du port ; même contrat observable que l'adaptateur HTTP (contratPatientGateway). */
export class PatientMemoire implements PatientGateway {
  readonly demasquages: { patient: string; identifiant: string; motif: string }[] = [];

  constructor(
    private readonly fiches: readonly FichePatient[],
    private readonly valeurs: Readonly<Record<string, string>> = {},
    private readonly types: readonly LibellesType[] = [],
  ) {}

  rechercher(criteres: CriteresRecherche): Promise<PagePatients> {
    const prefixe = criteres.nom.trim().toUpperCase();
    const trouves = this.fiches.filter((fiche) => fiche.nom.toUpperCase().startsWith(prefixe));
    return Promise.resolve({ elements: trouves, page: criteres.page, totalPages: Math.ceil(trouves.length / 20) });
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
}
