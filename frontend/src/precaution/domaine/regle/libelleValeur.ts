import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ValeurPrecaution } from "../modele/Precaution";

/** « CODE — libellé » d'une valeur du tenant ; l'identifiant brut si la valeur n'est plus listée. */
export function libelleValeur(valeurs: readonly ValeurPrecaution[], id: string, langue: string): string {
  const valeur = valeurs.find((candidate) => candidate.id === id);
  return valeur === undefined ? id : `${valeur.code} — ${libelleTraduit(valeur.libelles, langue, valeur.code)}`;
}
