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

/** Catalogue des types désigné (`null` : aucun), catalogues à désigner, types proposés et modes (ST-03 bis). */
export interface ParametresExposition {
  readonly catalogueTypesId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly types: readonly ValeurCatalogue[];
  readonly denombrements: readonly Denombrement[];
}

/** Exposition d'un patient ; `fin` nulle : en place. */
export interface Exposition {
  readonly id: string;
  readonly typeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string | null;
  readonly provenance: string;
  readonly declarePar: string;
  readonly precisions: PrecisionsIntervention;
}

/** Précisions d'une intervention (ST-21, ADR 0033) : chirurgien et type de chirurgie, chacun facultatif. */
export interface PrecisionsIntervention {
  readonly chirurgienCode: string | null;
  readonly chirurgienNom: string | null;
  readonly typeChirurgie: string | null;
}

export interface NouvelleExposition {
  readonly typeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly chirurgienCode: string;
  readonly chirurgienNom: string;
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
