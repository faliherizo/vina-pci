import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { InstallationAnalytique, ValeurAnalytique } from "../modele/Analytique";

/** Formats d'export proposés (règle 3), dans l'ordre de la maquette UI-12. */
export const FORMATS_EXPORT = ["XLSX", "CSV", "DOCX", "PPTX"] as const;

/** « CODE — libellé » d'une valeur du tenant ; l'identifiant brut si la valeur n'est plus listée. */
export function libelleValeur(valeurs: readonly ValeurAnalytique[], id: string, langue: string): string {
  const valeur = valeurs.find((candidate) => candidate.id === id);
  return valeur === undefined ? id : `${valeur.code} — ${libelleTraduit(valeur.libelles, langue, valeur.code)}`;
}

/** « CODE — nom » d'une installation ; l'identifiant brut si elle n'est plus listée. */
export function libelleInstallation(installations: readonly InstallationAnalytique[], id: string): string {
  const installation = installations.find((candidate) => candidate.id === id);
  return installation === undefined ? id : `${installation.code} — ${installation.nom}`;
}

/** Hauteur relative d'une barre de la courbe (0 à 100) : le plus grand pas atteint 100. */
export function hauteurRelative(cas: number, maximum: number): number {
  return maximum === 0 ? 0 : Math.round((cas / maximum) * 100);
}
