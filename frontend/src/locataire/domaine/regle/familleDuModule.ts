/** Familles de la console (ST-65, CA-5) : regroupement d'affichage seulement, sans effet sur les droits ni l'activation. */
export type FamilleModule = "socle" | "surveillance" | "donnees" | "analyse" | "autres";

/** Une Map : un code reçu (« toString », « constructor ») ne doit jamais atteindre une propriété héritée. */
const FAMILLES: ReadonlyMap<string, FamilleModule> = new Map<string, FamilleModule>([
  ["surveillance", "surveillance"], ["alerte", "surveillance"], ["eclosion", "surveillance"], ["precaution", "surveillance"],
  ["exposition", "surveillance"], ["evenement", "surveillance"], ["mortalite", "surveillance"],
  ["integration", "donnees"], ["laboratoire", "donnees"], ["parcours", "donnees"], ["transmission", "donnees"],
  ["analytique", "analyse"], ["extraction", "analyse"], ["notification", "analyse"],
]);

export const ORDRE_FAMILLES: readonly FamilleModule[] = ["socle", "surveillance", "donnees", "analyse", "autres"];

/** Un module du socle va toujours dans « socle » ; un module que la console ne connaît pas encore va dans « autres ». */
export function familleDuModule(code: string, estSocle: boolean): FamilleModule {
  if (estSocle) return "socle";
  return FAMILLES.get(code) ?? "autres";
}
