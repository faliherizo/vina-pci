import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ValeurCatalogue } from "../modele/Exposition";

/** Un nom de personne ne se traduit pas (ADR 0046) : libellé de la langue de référence, comme le serveur. */
const LANGUE_REFERENCE = "fr-CA";

/** « Nom (code) » d'un chirurgien du catalogue désigné (ST-37). */
export function libelleChirurgien(valeur: ValeurCatalogue): string {
  return `${libelleTraduit(valeur.libelles, LANGUE_REFERENCE, valeur.code)} (${valeur.code})`;
}

/** Chirurgiens proposés à la déclaration : valeurs en vigueur seulement, dans l'ordre du catalogue. */
export function chirurgiensProposes(valeurs: readonly ValeurCatalogue[]): readonly { readonly valeur: string; readonly libelle: string }[] {
  return valeurs.filter((valeur) => valeur.estEnVigueur).map((valeur) => ({ valeur: valeur.id, libelle: libelleChirurgien(valeur) }));
}
