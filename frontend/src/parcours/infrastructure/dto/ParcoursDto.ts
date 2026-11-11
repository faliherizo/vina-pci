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
}

export interface InstallationDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface UniteDto {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}
