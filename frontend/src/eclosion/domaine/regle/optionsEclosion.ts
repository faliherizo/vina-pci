import type { InstallationEclosion, ValeurCatalogue } from "../modele/Eclosion";
import { libelleValeur } from "./libelleValeur";

/** Option d'une liste de choix : valeur transmise et libellé affiché. */
export interface OptionEclosion {
  readonly valeur: string;
  readonly libelle: string;
}

/** Valeurs en vigueur d'un catalogue désigné, libellées « CODE — libellé ». */
export function optionsValeurs(valeurs: readonly ValeurCatalogue[], langue: string): readonly OptionEclosion[] {
  return valeurs.filter((valeur) => valeur.estEnVigueur).map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(valeurs, valeur.id, langue) }));
}

export function optionsInstallations(installations: readonly InstallationEclosion[]): readonly OptionEclosion[] {
  return installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }));
}

/** Code de l'installation ; l'identifiant brut si elle n'est plus listée (fermée ou hors portée). */
export function codeInstallation(installations: readonly InstallationEclosion[], id: string | null): string {
  if (id === null) return "—";
  return installations.find((installation) => installation.id === id)?.code ?? id;
}
