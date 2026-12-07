import type { OrigineRepriseDto } from "../../../commun/infrastructure/dto/OrigineRepriseDto";

export interface ValeurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface ParametresAlerteDto {
  readonly catalogueAgentsId?: string | null;
  readonly catalogueMotifsFinId?: string | null;
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly agents: readonly ValeurDto[];
  readonly motifsFin: readonly ValeurDto[];
}

export interface PortageDto {
  readonly id: string;
  readonly patientId: string;
  readonly agentId: string;
  readonly debut: string;
  readonly casId?: string | null;
  readonly declarePar: string;
  readonly fin?: string | null;
  readonly motifFinId?: string | null;
  readonly origine?: OrigineRepriseDto | null;
}

export interface AlerteDto {
  readonly id: string;
  readonly patientId: string;
  readonly agentId: string;
  readonly installationId: string;
  readonly nature: string;
  readonly moment: string;
  readonly emiseLe: string;
  readonly accusePar?: string | null;
  readonly accuseLe?: string | null;
}

export interface PageDto<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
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

export interface ContactDto {
  readonly patientId: string;
  readonly minutes: number;
  readonly estSuivi: boolean;
  readonly expositions: readonly { readonly installationId: string; readonly uniteId: string; readonly debut: string; readonly fin: string; readonly minutes: number }[];
}

export interface UniteDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface SuiviContactsDto {
  readonly crees: number;
}
