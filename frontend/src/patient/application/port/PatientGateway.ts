import type { CriteresRecherche, FichePatient, LibellesType, PagePatients, ParametresPatient } from "../../domaine/modele/Patient";

/** Accès aux patients du tenant. La recherche transmet ses critères dans le corps, jamais dans l'URL. */
export interface PatientGateway {
  rechercher(criteres: CriteresRecherche): Promise<PagePatients>;
  consulter(id: string): Promise<FichePatient>;
  /** Libellés des types d'identifiant du tenant (référentiel borné), pour afficher la fiche. */
  libellesTypes(): Promise<readonly LibellesType[]>;
  demasquer(patient: string, identifiant: string, motif: string): Promise<string>;
  /** Catalogue des sexes désigné et ses valeurs (ST-13 bis). */
  lireParametres(): Promise<ParametresPatient>;
  /** `null` retire la désignation. */
  designer(catalogueSexes: string | null): Promise<void>;
}
