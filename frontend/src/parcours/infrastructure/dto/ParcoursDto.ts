export interface MouvementDto {
  readonly uniteId: string;
  readonly debut: string;
  readonly nature: "ADMISSION" | "TRANSFERT" | "SORTIE";
  readonly annuleLe?: string | null;
}

export interface SejourDto {
  readonly id: string;
  readonly installationId: string;
  readonly numeroVisite: string;
  readonly admisLe: string;
  readonly sortiLe?: string | null;
  readonly uniteCouranteId?: string | null;
  readonly mouvements: readonly MouvementDto[];
  readonly clinique?: CliniqueDto | null;
}

export interface CodeCliniqueDto {
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

export interface CliniqueDto {
  readonly medecinTraitant?: { readonly code: string; readonly nom: string } | null;
  readonly specialite?: CodeCliniqueDto | null;
  readonly raisonAdmission?: CodeCliniqueDto | null;
  readonly diagnostic?: { readonly code: string; readonly libelle: string; readonly systeme: string } | null;
}

export interface InstallationDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly estActive?: boolean;
}

export interface UniteDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface SejourListeDto {
  readonly id: string;
  readonly patientId: string;
  readonly numeroVisite: string;
  readonly admisLe: string;
  readonly sortiLe?: string | null;
  readonly dureeJours: number;
  readonly clinique?: CliniqueDto | null;
}

export interface PageSejoursDto {
  readonly elements: readonly SejourListeDto[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}
