/** Provenance (ST-34) ; les champs nuls peuvent être absents de la réponse. */
export interface OrigineDto {
  readonly date: "SAISIE" | "INTERFACE";
  readonly cause?: "SAISIE" | "INTERFACE" | null;
  readonly dateSaisieRemplacee?: string | null;
  readonly modifiePar?: string | null;
  readonly modifieLe?: string | null;
}

export interface DecesDto {
  readonly id: string;
  readonly patientId: string;
  readonly installationId: string;
  readonly date: string;
  readonly cause?: string | null;
  readonly imputabilite: string;
  readonly declarePar: string;
  readonly declareLe: string;
  readonly origine: OrigineDto;
}

/** `deces` nul ou absent : aucun décès actif. */
export interface DecesPatientDto {
  readonly deces?: DecesDto | null;
}

export interface LigneMortaliteDto {
  readonly deces: DecesDto;
  readonly portages: readonly { readonly agentId: string; readonly debut: string }[];
  readonly diagnostics: readonly { readonly casId: string; readonly programmeId: string; readonly debut: string; readonly nosocomial: boolean }[];
  readonly associe: boolean;
}

export interface RapportMortaliteDto {
  readonly totaux: { readonly deces: number; readonly associes: number; readonly attribuables: number };
  readonly lignes: { readonly elements: readonly LigneMortaliteDto[]; readonly page: number; readonly totalPages: number };
}

export interface IdentifiantCreeDto {
  readonly id: string;
}

export interface InstallationDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly estActive: boolean;
}

export interface ValeurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

/** Seuls les agents sont lus des paramètres des alertes. */
export interface ParametresAlerteDto {
  readonly agents: readonly ValeurDto[];
}

/** Seuls les programmes sont lus des paramètres de la surveillance. */
export interface ParametresSurveillanceDto {
  readonly valeurs: { readonly programmes: readonly ValeurDto[] };
}
