/** Date locale AAAA-MM-JJ, tant de jours avant aujourd'hui (une date de début n'est jamais future). */
export function joursAvant(jours: number): string {
  const moment = new Date(Date.now() - jours * 24 * 3600 * 1000);
  const deux = (nombre: number) => String(nombre).padStart(2, "0");
  return `${String(moment.getFullYear())}-${deux(moment.getMonth() + 1)}-${deux(moment.getDate())}`;
}

/** Libellé « code — libellé » des listes de valeurs de catalogue. */
export const libelleValeur = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Texte cherché littéralement dans une expression régulière. */
export const litteral = (texte: string) => texte.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
