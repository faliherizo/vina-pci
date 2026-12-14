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

/**
 * Déclencheurs désignés : état (`null` : aucun, rien n'est transmis) et programmes déclarables vers SI-SPIN ; renvoi du statut de
 * porteur au système d'admission (ST-28, désactivé par défaut) ; déclarations SI-SPIN saisies à la main (ST-76, désactivé par défaut).
 */
export interface Designation {
  readonly etatDeclencheur: string | null;
  readonly programmes: readonly string[];
  readonly portagesVersAdmission: boolean;
  readonly declarationsManuelles: boolean;
}

/** Statut d'une transmission ; « à saisir » et « saisie manuellement » relèvent du mode manuel SI-SPIN (ST-76). */
export type StatutTransmission = "EN_ATTENTE" | "TRANSMISE" | "EXCEPTION" | "A_SAISIR" | "SAISIE_MANUELLE";

/** Destination externe : surveillance provinciale (SI-SPIN) ou système d'admission (ST-28). */
export type DestinationTransmission = "SI_SPIN" | "ADMISSION";

/**
 * Filtres de la file (ST-76), chacun facultatif. Sans la permission de paramétrer, le serveur ne rend de toute façon que les
 * déclarations destinées à SI-SPIN.
 */
export interface FiltreFile {
  readonly statut?: StatutTransmission;
  readonly destination?: DestinationTransmission;
}

/** Nature de l'élément transmis : décision de cas (ST-07) ou mouvement de portage (ST-28). */
export type NatureTransmission = "CAS" | "PORTAGE";

/**
 * Transmission de la file : destination, nature et élément visé, identifiant interne du patient (`null` : inconnu), statut, tentatives
 * comptées, prochain essai et motif du dernier écart.
 */
export interface Transmission {
  readonly id: string;
  readonly destination: string;
  readonly nature: NatureTransmission;
  readonly objet: string;
  readonly patient: string | null;
  readonly statut: StatutTransmission;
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
