import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ChampSaisie, Evenement, OptionChamp } from "../modele/Evenement";

/** « CODE — libellé » d'une valeur de liste ; sinon la valeur telle que saisie. */
export function libelleOption(option: OptionChamp | undefined, valeur: string, langue: string): string {
  return option === undefined ? valeur : `${option.code} — ${libelleTraduit(option.libelles, langue, option.code)}`;
}

/** Valeur affichée d'un champ d'un événement : libellé pour une liste, texte saisi sinon ; `null` si le champ est vide. */
export function valeurAffichee(evenement: Evenement, champ: ChampSaisie, langue: string): string | null {
  const valeur = evenement.valeurs[champ.code];
  if (valeur === undefined) return null;
  return champ.type === "LISTE" ? libelleOption(evenement.valeursDeListe[valeur], valeur, langue) : valeur;
}
