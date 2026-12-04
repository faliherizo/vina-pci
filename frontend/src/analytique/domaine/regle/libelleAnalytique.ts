import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { AxeVentilation, Exercice, InstallationAnalytique, StrategiePeriodes, ValeurAnalytique } from "../modele/Analytique";

/** Formats d'export proposés (règle 3), dans l'ordre de la maquette UI-12. */
export const FORMATS_EXPORT = ["XLSX", "CSV", "DOCX", "PPTX", "PDF"] as const;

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

/** Axes de ventilation proposés, dans l'ordre d'affichage (ST-16 b, ST-21, ST-24, ST-36) ; unité, âge et clientèle : ST-36 b. */
export const AXES_VENTILATION: readonly AxeVentilation[] = ["SPECIALITE", "MEDECIN", "PERIODE_FINANCIERE", "CHIRURGIEN", "TYPE_CHIRURGIE",
  "PATHOGENE", "MISSION"];

/** Méthodes de découpage d'un exercice proposées par le serveur (ST-16 b, H-6). */
export const STRATEGIES_PERIODES: readonly StrategiePeriodes[] = ["TREIZE_PERIODES", "MENSUELLE"];

/** Premier et dernier jour d'un exercice ; vides pour un exercice sans période (jamais rendu par l'API). */
export function bornesExercice(exercice: Exercice): { readonly debut: string; readonly fin: string } {
  return { debut: exercice.periodes[0]?.debut ?? "", fin: exercice.periodes.at(-1)?.fin ?? "" };
}
