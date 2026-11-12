/** Catégorie proposée par la plateforme et ses bornes de durée, en jours (MT-08 b). */
export interface CategorieRetention {
  readonly nom: string;
  readonly minimum: number;
  readonly maximum: number;
}

/** Durées fixées par le tenant (une catégorie absente n'est jamais purgée) et catégories proposées. */
export interface DureesRetention {
  readonly durees: Readonly<Record<string, number>>;
  readonly categories: readonly CategorieRetention[];
}

/** Purge consignée : catégorie, date limite appliquée, nombre de lignes détruites, moment. */
export interface PurgeConsignee {
  readonly id: string;
  readonly categorie: string;
  readonly avant: string;
  readonly detruites: number;
  readonly executeeLe: string;
}

export interface PagePurges {
  readonly elements: readonly PurgeConsignee[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/**
 * Durées saisies : un champ vide retire la durée ; une saisie non numérique devient NaN, envoyé comme null, que le serveur refuse
 * sur son champ.
 */
export function dureesSaisies(saisies: Readonly<Record<string, string>>): Record<string, number> {
  return Object.fromEntries(Object.entries(saisies).filter(([, texte]) => texte.trim() !== "")
    .map(([categorie, texte]) => [categorie, Number(texte.trim())]));
}
