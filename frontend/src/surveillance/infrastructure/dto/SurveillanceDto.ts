export interface CritereDto {
  readonly type: "ORGANISME" | "SPECIMEN" | "DELAI_ADMISSION";
  readonly valeurs: readonly string[];
  readonly heures?: number | null;
}

export interface VersionDto {
  readonly numero: number;
  readonly criteres: readonly CritereDto[];
  readonly auteur: string;
  readonly effetDu?: string | null;
  readonly approbateur?: string | null;
}

export interface DefinitionDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly programmeId: string;
  readonly versions: readonly VersionDto[];
}

export interface ValeurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface ParametresSurveillanceDto {
  readonly catalogueProgrammesId?: string | null;
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly programmes: readonly ValeurDto[];
  readonly organismes: readonly ValeurDto[];
  readonly specimens: readonly ValeurDto[];
}

export interface IdentifiantCreeDto {
  readonly id: string;
}

export interface NumeroVersionDto {
  readonly numero: number;
}

export interface SimulationDto {
  readonly resultatsEvalues: number;
  readonly candidats: number;
  readonly estTronquee: boolean;
}
