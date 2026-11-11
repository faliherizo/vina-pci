import type { Sejour } from "../../domaine/modele/Parcours";

/** Séjours d'un patient dans la portée de l'utilisateur (ST-04), installations et unités désignées par leur libellé. */
export interface ParcoursGateway {
  listerSejours(patient: string): Promise<readonly Sejour[]>;
}
