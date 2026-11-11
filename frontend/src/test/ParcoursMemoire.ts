import type { ParcoursGateway } from "../parcours/application/port/ParcoursGateway";
import type { Sejour } from "../parcours/domaine/modele/Parcours";

/** Doublure en mémoire : séjours déjà libellés, par patient. */
export class ParcoursMemoire implements ParcoursGateway {
  constructor(private readonly sejours: Readonly<Record<string, readonly Sejour[]>> = {}) {}

  listerSejours(patient: string): Promise<readonly Sejour[]> {
    return Promise.resolve(this.sejours[patient] ?? []);
  }
}
