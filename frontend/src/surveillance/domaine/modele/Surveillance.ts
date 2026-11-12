export type TypeCritere = "ORGANISME" | "SPECIMEN" | "DELAI_ADMISSION";

/** Critère d'une version : type du code, valeurs de catalogue du tenant ou seuil en heures. */
export interface Critere {
  readonly type: TypeCritere;
  readonly valeurs: readonly string[];
  readonly heures: number | null;
}

/** Version d'une définition ; `effetDu` nul : brouillon. */
export interface Version {
  readonly numero: number;
  readonly criteres: readonly Critere[];
  readonly auteur: string;
  readonly effetDu: string | null;
  readonly approbateur: string | null;
}

export interface Definition {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly programmeId: string;
  readonly versions: readonly Version[];
}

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

/** Catalogue des programmes désigné (`null` : aucun) et valeurs proposées aux définitions et aux critères. */
export interface ParametresSurveillance {
  readonly catalogueProgrammesId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly programmes: readonly ValeurCatalogue[];
  readonly organismes: readonly ValeurCatalogue[];
  readonly specimens: readonly ValeurCatalogue[];
}

export interface NouvelleDefinition {
  readonly code: string;
  readonly libelle: string;
  readonly programmeId: string;
}

export interface Simulation {
  readonly resultatsEvalues: number;
  readonly candidats: number;
  readonly estTronquee: boolean;
}
