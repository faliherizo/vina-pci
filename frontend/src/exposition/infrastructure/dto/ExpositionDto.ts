export interface ValeurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface ParametresExpositionDto {
  readonly catalogueTypesId?: string | null;
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly types: readonly ValeurDto[];
  readonly denombrements: readonly { readonly typeId: string; readonly mode: "JOURS" | "EVENEMENTS" }[];
  readonly catalogueChirurgiensId?: string | null;
  readonly chirurgiens?: readonly ValeurDto[] | null;
}

export interface ExpositionDto {
  readonly id: string;
  readonly patientId: string;
  readonly typeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin?: string | null;
  readonly provenance: string;
  readonly precisions?: { readonly chirurgienCode?: string | null; readonly chirurgienNom?: string | null;
    readonly typeChirurgie?: string | null } | null;
  readonly declarePar: string;
}

export interface DenominateursDto {
  readonly patientsJours: number;
  readonly valeurs: readonly { readonly typeId: string; readonly mode: "JOURS" | "EVENEMENTS"; readonly valeur: number }[];
}

export interface PageDto<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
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
