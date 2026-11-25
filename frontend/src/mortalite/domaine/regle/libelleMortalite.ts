import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { InstallationMortalite, ValeurLibellee } from "../modele/Mortalite";

/** « CODE — libellé » d'une valeur du tenant ; l'identifiant brut si la valeur n'est pas connue (catalogue non lisible ou retiré). */
export function libelleValeur(valeurs: readonly ValeurLibellee[], id: string, langue: string): string {
  const valeur = valeurs.find((candidate) => candidate.id === id);
  return valeur === undefined ? id : `${valeur.code} — ${libelleTraduit(valeur.libelles, langue, valeur.code)}`;
}

/** « CODE — nom » d'une installation ; l'identifiant brut si elle n'est plus listée. */
export function libelleInstallation(installations: readonly InstallationMortalite[], id: string): string {
  const installation = installations.find((candidate) => candidate.id === id);
  return installation === undefined ? id : `${installation.code} — ${installation.nom}`;
}
