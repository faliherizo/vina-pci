export interface ValeurCatalogue {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface CatalogueDisponible {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

/** Stratégies de dénombrement du code (règle 3) ; l'association type → mode est une donnée du tenant. */
export type ModeDenombrement = "JOURS" | "EVENEMENTS";

export interface Denombrement {
  readonly typeId: string;
  readonly mode: ModeDenombrement;
}

/**
 * Catalogue des types désigné (`null` : aucun), catalogues à désigner, types proposés et modes (ST-03 bis) ; catalogue des chirurgiens
 * désigné dans le référentiel et ses valeurs, retirées comprises (ST-37, ADR 0046).
 */
export interface ParametresExposition {
  readonly catalogueTypesId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly types: readonly ValeurCatalogue[];
  readonly denombrements: readonly Denombrement[];
  readonly catalogueChirurgiensId: string | null;
  readonly chirurgiens: readonly ValeurCatalogue[];
}

/** Exposition d'un patient ; `fin` nulle : en place ; `patientId` : dossier d'origine (ST-38 b). */
export interface Exposition {
  readonly id: string;
  readonly patientId: string;
  readonly typeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string | null;
  readonly provenance: string;
  readonly declarePar: string;
  readonly precisions: PrecisionsIntervention;
}

/** Précisions d'une intervention (ST-21, ADR 0033) : chirurgien (code et nom lu dans le catalogue, ST-37) et type de chirurgie. */
export interface PrecisionsIntervention {
  readonly chirurgienCode: string | null;
  readonly chirurgienNom: string | null;
  readonly typeChirurgie: string | null;
}

/** Saisie d'une exposition ; le chirurgien est l'identifiant d'une valeur du catalogue des chirurgiens, jamais un nom (ST-37). */
export interface NouvelleExposition {
  readonly typeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly chirurgienId: string;
  readonly typeChirurgie: string;
}

/** Dénominateurs d'une installation sur une période (règle 4, CA-3). */
export interface Denominateurs {
  readonly patientsJours: number;
  readonly valeurs: readonly { readonly typeId: string; readonly mode: ModeDenombrement; readonly valeur: number }[];
}

export interface DemandeDenominateurs {
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
}

export interface InstallationExposition {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface Page<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
}
