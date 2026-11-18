import type { ValeurDesignable } from "../modele/Transmission";

/**
 * Valeurs proposées : celles en vigueur, plus celles déjà désignées même retirées depuis, pour qu'un enregistrement ne les
 * abandonne jamais à l'insu de l'administrateur.
 */
export function valeursProposees(valeurs: readonly ValeurDesignable[], designees: readonly string[]): readonly ValeurDesignable[] {
  return valeurs.filter((valeur) => valeur.estEnVigueur || designees.includes(valeur.id));
}
