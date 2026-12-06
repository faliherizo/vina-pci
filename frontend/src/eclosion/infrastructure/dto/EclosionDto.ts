export interface ValeurDto {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface ParametresEclosionDto {
  readonly catalogueCategoriesId?: string | null;
  readonly catalogueAgentsId?: string | null;
  readonly catalogueMesuresId?: string | null;
  readonly catalogueProgrammesId?: string | null;
  readonly catalogues: readonly { readonly id: string; readonly code: string; readonly libelles: Readonly<Record<string, string>> }[];
  readonly categories: readonly ValeurDto[];
  readonly agents: readonly ValeurDto[];
  readonly mesures: readonly ValeurDto[];
  readonly programmes: readonly ValeurDto[];
  readonly regles: readonly { readonly programmeId: string; readonly seuil: number; readonly fenetreJours: number }[];
}

export interface EclosionDto {
  readonly id: string;
  readonly numero: string;
  readonly categorieId: string;
  readonly agentId?: string | null;
  readonly debut: string;
  readonly fin?: string | null;
  readonly lieux: readonly string[];
  readonly nombreCas: number;
}

export interface CasRattacheDto {
  readonly casId: string;
  readonly patientId?: string | null;
  readonly installationId?: string | null;
  readonly debut?: string | null;
  readonly justification: string;
  readonly rattachePar: string;
  readonly rattacheLe: string;
}

export interface DetailEclosionDto {
  readonly eclosion: EclosionDto;
  readonly ouvertePar: string;
  readonly ouverteLe: string;
  readonly mesures: readonly string[];
  readonly cas: readonly CasRattacheDto[];
  readonly clotureePar?: string | null;
  readonly clotureeLe?: string | null;
  readonly courbe: readonly { readonly jour: string; readonly nombre: number }[];
  /** Système maison dont l'éclosion a été reprise (ST-50) ; absent pour une éclosion ouverte dans la plateforme. */
  readonly reprisDe?: string | null;
}

export interface SignalDto {
  readonly programmeId: string;
  readonly seuil: number;
  readonly fenetreJours: number;
  readonly installationId: string;
  readonly cas: readonly string[];
}

export interface CasDto {
  readonly id: string;
  readonly programmeId: string;
  readonly installationId?: string | null;
  readonly debut: string;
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
