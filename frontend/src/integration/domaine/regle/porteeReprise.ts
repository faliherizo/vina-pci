import type { NatureReprise } from "../modele/Integration";

/** Profondeur proposée par défaut (hypothèse Q-105, ST-52) : deux ans avant le jour. */
export const ANNEES_PAR_DEFAUT = 2;

/** Date « Reprendre depuis » proposée : même jour, deux ans plus tôt, au format ISO (AAAA-MM-JJ) attendu par le champ date. */
export function depuisParDefaut(aujourdhui: Date): string {
  const depuis = new Date(Date.UTC(aujourdhui.getFullYear() - ANNEES_PAR_DEFAUT, aujourdhui.getMonth(), aujourdhui.getDate()));
  return depuis.toISOString().slice(0, 10);
}

/** Codes d'agent saisis, séparés par des virgules ou des points-virgules : sans blancs ni codes vides ; aucun = tous les agents. */
export function agentsSaisis(texte: string): readonly string[] {
  return texte.split(/[,;]/).map((code) => code.trim()).filter((code) => code !== "");
}

/** Seuls les portages portent l'agent au gabarit : le filtre d'agents ne vaut que pour eux (ST-52). */
export function filtreAgents(nature: NatureReprise): boolean {
  return nature === "PORTAGE";
}
