export interface CritereDto {
  readonly type: "ORGANISME" | "SPECIMEN" | "DELAI_ADMISSION" | "EXPOSITION";
  readonly valeurs: readonly string[];
  readonly heures?: number | null;
  readonly heuresRetrait?: number | null;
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
  readonly workflow: {
    readonly catalogueEtatsId?: string | null;
    readonly catalogueMotifsId?: string | null;
    readonly etatInitialId?: string | null;
    readonly transitions: readonly { readonly departId: string; readonly arriveeId: string }[];
  };
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly valeurs: {
    readonly programmes: readonly ValeurDto[];
    readonly organismes: readonly ValeurDto[];
    readonly specimens: readonly ValeurDto[];
    readonly etats: readonly ValeurDto[];
    readonly motifs: readonly ValeurDto[];
    readonly expositions?: readonly ValeurDto[];
  };
}

export interface CasDto {
  readonly id: string;
  readonly patientId: string;
  readonly programmeId: string;
  readonly installationId?: string | null;
  readonly debut: string;
  readonly signaleLe: string;
  readonly detection?: { readonly definitionId: string; readonly numeroVersion: number; readonly resultatId: string } | null;
  readonly declarePar?: string | null;
  /** Système source d'un cas repris (ST-49) ; `declarePar` porte alors le pilote. */
  readonly reprisDe?: string | null;
  readonly etatId?: string | null;
  readonly version: number;
  readonly acquisition?: string | null;
}

export interface SeuilNosocomialDto {
  readonly seuilHeures?: number | null;
}

export interface PageCasDto {
  readonly elements: readonly CasDto[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

export interface DetailCasDto {
  readonly cas: CasDto;
  readonly decisions: readonly {
    readonly id: string;
    readonly departId: string;
    readonly arriveeId: string;
    readonly motifId: string;
    readonly auteur: string;
    readonly decideLe: string;
    readonly numeroVersion?: number | null;
  }[];
}

export interface InstallationDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly estActive: boolean;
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
