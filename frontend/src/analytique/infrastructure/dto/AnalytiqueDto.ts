/** Libellés par langue, tels que l'API les renvoie. */
type LibellesDto = Readonly<Record<string, string>>;

export interface IndicateurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: LibellesDto;
  readonly programmeId: string;
  readonly etats: readonly string[];
  readonly denominateur: string;
  readonly typeExpositionId?: string | null;
  readonly multiplicateur: number;
  readonly version: number;
}

export interface ResultatIndicateurDto {
  readonly indicateur: IndicateurDto;
  readonly installationId?: string | null;
  readonly debut: string;
  readonly fin: string;
  readonly numerateur: number;
  readonly denominateur: number;
  readonly valeur?: number | null;
}

export interface CourbeDto {
  readonly programmeId: string;
  readonly granularite: string;
  readonly points: readonly { readonly debut: string; readonly cas: number }[];
  readonly ventilation: readonly { readonly installationId: string; readonly cas: number }[];
}

/** Courbes comparées (ST-35) ; installation absente ou nulle : toute la portée. */
export interface ComparaisonCourbesDto {
  readonly programmeId: string;
  readonly mode: string;
  readonly granularite: string;
  readonly series: readonly {
    readonly installationId?: string | null;
    readonly debut: string;
    readonly fin: string;
    readonly points: readonly { readonly debut: string; readonly cas: number }[];
  }[];
}

export interface ValeurAnalytiqueDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: LibellesDto;
  readonly estEnVigueur: boolean;
}

export interface ParametresAnalytiqueDto {
  readonly programmes: readonly ValeurAnalytiqueDto[];
  readonly etats: readonly ValeurAnalytiqueDto[];
  readonly typesExposition: readonly ValeurAnalytiqueDto[];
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

export interface PeriodeFinanciereDto {
  readonly numero: number;
  readonly debut: string;
  readonly fin: string;
}

export interface LigneVentileeDto {
  readonly cle: string;
  readonly code: string;
  readonly nom?: string | null;
  readonly libelles?: Readonly<Record<string, string>>;
  readonly periode?: PeriodeFinanciereDto | null;
  readonly numerateur: number;
  readonly denominateur: number;
  readonly valeur?: number | null;
}

export interface ResultatVentileDto {
  readonly global: ResultatIndicateurDto;
  readonly axe: string;
  readonly lignes: readonly LigneVentileeDto[];
  readonly nonAttribues: number;
}

export interface VentilationParPeriodeDto {
  readonly exercice: ResultatVentileDto;
  readonly periodes: readonly { readonly periode: PeriodeFinanciereDto; readonly ventilation: ResultatVentileDto }[];
}

export interface ExerciceDto {
  readonly id: string;
  readonly nom: string;
  readonly periodes: readonly PeriodeFinanciereDto[];
}

/** Âges de début des tranches du tenant (ST-36 b). */
export interface TranchesAgeDto {
  readonly bornes: readonly number[];
}
