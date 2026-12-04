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

/** Préfixe de l'auteur d'un décès reçu de l'ADT (ST-34) : `hl7:<système source>`. */
const PREFIXE_INTERFACE = "hl7:";

/** Système source d'un auteur reçu de l'ADT, `null` pour une personne. */
export function systemeDeLAuteur(auteur: string): string | null {
  return auteur.startsWith(PREFIXE_INTERFACE) ? auteur.slice(PREFIXE_INTERFACE.length) : null;
}
