import type { OrigineRepriseDto } from "../../../commun/infrastructure/dto/OrigineRepriseDto";

export interface PrecautionDto {
  readonly id: string;
  readonly patientId: string;
  readonly installationId: string;
  readonly typeId: string;
  readonly motifId: string;
  readonly debut: string;
  readonly fin?: string | null;
  readonly motifLeveeId?: string | null;
  readonly origine?: OrigineRepriseDto | null;
}

export interface PagePrecautionsDto {
  readonly elements: readonly PrecautionDto[];
  readonly page: number;
  readonly totalPages: number;
}

export interface IdentifiantCreeDto {
  readonly id: string;
}

export interface ValeurPrecautionDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface ParametresPrecautionDto {
  readonly catalogueTypesId?: string | null;
  readonly catalogueMotifsId?: string | null;
  readonly catalogueMotifsLeveeId?: string | null;
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly types: readonly ValeurPrecautionDto[];
  readonly motifs: readonly ValeurPrecautionDto[];
  readonly motifsLevee: readonly ValeurPrecautionDto[];
}

export interface InstallationDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly estActive: boolean;
}
