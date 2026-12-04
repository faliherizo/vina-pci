/** Avis d'arrêt planifié saisi dans la console (ST-41) : instants ISO 8601, message dans les deux langues, tenants visés. */
export interface NouvelAvisArret {
  /** `null` : date non saisie ou invalide, refusée par le serveur sur ce champ. */
  readonly debut: string | null;
  readonly fin: string | null;
  readonly messageFr: string;
  readonly messageEn: string;
  readonly tousLesLocataires: boolean;
  readonly locataires: readonly string[];
}

/** Avis publié, tel que la console le liste ; `retireLe` vaut `null` tant qu'il n'est pas retiré. */
export interface AvisArret {
  readonly id: string;
  readonly debut: string;
  readonly fin: string;
  readonly messageFr: string;
  readonly messageEn: string;
  readonly tousLesLocataires: boolean;
  readonly locataires: readonly string[];
  readonly publieLe: string;
  readonly retireLe: string | null;
}

export interface PageAvisArret {
  readonly elements: readonly AvisArret[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/** Arrêt annoncé par le bandeau d'un tenant (ST-41, règle 5). */
export interface ArretEnVigueur {
  readonly id: string;
  readonly debut: string;
  readonly fin: string;
  readonly messageFr: string;
  readonly messageEn: string;
}

/** État d'un avis pour la console, à un instant donné. */
export type StatutAvisArret = "A_VENIR" | "EN_COURS" | "TERMINE" | "RETIRE";
