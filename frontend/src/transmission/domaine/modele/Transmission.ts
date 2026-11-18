/** Valeur d'un catalogue du tenant proposée à la désignation (état du workflow ou programme déclarable). */
export interface ValeurDesignable {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

/** États du workflow et programmes déclarables du tenant, parmi lesquels désigner le déclencheur (ST-07 a, règle 1). */
export interface ReferentielDesignation {
  readonly etats: readonly ValeurDesignable[];
  readonly programmes: readonly ValeurDesignable[];
}

/** Déclencheur désigné : état (`null` : aucun, rien n'est transmis) et programmes déclarables. */
export interface Designation {
  readonly etatDeclencheur: string | null;
  readonly programmes: readonly string[];
}

/** Transmission de la file : destination, statut, tentatives comptées, prochain essai et motif du dernier écart. */
export interface Transmission {
  readonly id: string;
  readonly destination: string;
  readonly cas: string;
  readonly statut: string;
  readonly tentatives: number;
  readonly prochainEssai: string;
  readonly motif: string | null;
  readonly prepareeLe: string;
}

export interface PageTransmissions {
  readonly elements: readonly Transmission[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}
