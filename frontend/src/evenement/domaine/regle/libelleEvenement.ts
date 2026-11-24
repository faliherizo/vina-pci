import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ChampSaisie, Evenement, FormulaireSaisie, OptionChamp } from "../modele/Evenement";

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

/** ST-19 : champs de liste d'un formulaire, seuls proposés à la répartition du rapport. */
export function champsDeListe(formulaire: FormulaireSaisie | undefined): readonly ChampSaisie[] {
  return (formulaire?.champs ?? []).filter((champ) => champ.type === "LISTE");
}

/** ST-19 : libellé d'une valeur de répartition ; null (non renseigné) rendu par l'écran, identifiant inconnu gardé tel quel. */
export function libelleValeurRapport(champ: ChampSaisie | undefined, valeur: string, langue: string): string {
  return libelleOption(champ?.options.find((option) => option.id === valeur), valeur, langue);
}
