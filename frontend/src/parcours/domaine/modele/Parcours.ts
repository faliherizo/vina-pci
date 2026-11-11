export type NatureMouvement = "ADMISSION" | "TRANSFERT" | "SORTIE";

/** Mouvement d'un séjour ; `annuleLe` non nul : annulé (A12, A13), conservé dans l'historique. */
export interface Mouvement {
  readonly unite: string;
  readonly debut: string;
  readonly nature: NatureMouvement;
  readonly annuleLe: string | null;
}

/** Séjour d'un patient, provenance comprise (installation, numéro de visite) ; état calculé par le serveur. */
export interface Sejour {
  readonly id: string;
  readonly installation: string;
  readonly numeroVisite: string;
  readonly admisLe: string;
  readonly sortiLe: string | null;
  readonly uniteCourante: string | null;
  readonly mouvements: readonly Mouvement[];
}
