/** États d'une clé d'extraction (ST-45) : une clé révoquée le reste, même après son échéance. */
export type EtatCle = "ACTIVE" | "EXPIREE" | "REVOQUEE";

/** Clé d'extraction de la personne connectée, telle que la liste la montre : jamais son secret. */
export interface CleExtraction {
  readonly id: string;
  readonly libelle: string;
  readonly etat: EtatCle;
  readonly emiseLe: string;
  readonly expireLe: string;
  readonly revoqueeLe: string | null;
  readonly derniereUtilisation: string | null;
}

export interface PageClesExtraction {
  readonly elements: readonly CleExtraction[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/** Saisie d'une clé : libellé et durée en jours (vide : 30 jours). */
export interface NouvelleCle {
  readonly libelle: string;
  readonly joursValidite: string;
}

/** Clé tout juste émise : le texte complet n'est montré qu'une fois. */
export interface CleEmise {
  readonly id: string;
  readonly cle: string;
  readonly expireLe: string;
}
