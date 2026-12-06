export interface ValeurCatalogue {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface CatalogueDisponible {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

export interface RegleSignal {
  readonly programmeId: string;
  readonly seuil: number;
  readonly fenetreJours: number;
}

/** Catalogues désignés (`null` : aucun), catalogues à désigner, valeurs proposées et règles de signal (ST-06). */
export interface ParametresEclosion {
  readonly catalogueCategoriesId: string | null;
  readonly catalogueAgentsId: string | null;
  readonly catalogueMesuresId: string | null;
  readonly catalogueProgrammesId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly categories: readonly ValeurCatalogue[];
  readonly agents: readonly ValeurCatalogue[];
  readonly mesures: readonly ValeurCatalogue[];
  readonly programmes: readonly ValeurCatalogue[];
  readonly regles: readonly RegleSignal[];
}

export type DesignationEclosion = Pick<ParametresEclosion,
  "catalogueCategoriesId" | "catalogueAgentsId" | "catalogueMesuresId" | "catalogueProgrammesId">;

/** Ligne du registre ; `fin` nulle : ouverte. */
export interface Eclosion {
  readonly id: string;
  readonly numero: string;
  readonly categorieId: string;
  readonly agentId: string | null;
  readonly debut: string;
  readonly fin: string | null;
  readonly lieux: readonly string[];
  readonly nombreCas: number;
}

/** Cas rattaché : ce que la surveillance en dit (`debut` nul s'il n'est plus lisible) et la trace du rattachement. */
export interface CasRattache {
  readonly casId: string;
  readonly patientId: string | null;
  readonly installationId: string | null;
  readonly debut: string | null;
  readonly justification: string;
  readonly rattachePar: string;
  readonly rattacheLe: string;
}

export interface PointCourbe {
  readonly jour: string;
  readonly nombre: number;
}

/** Fiche d'une éclosion (CA-4) : ligne du temps et courbe épidémique ; aucun nom. */
export interface DetailEclosion {
  readonly eclosion: Eclosion;
  readonly ouvertePar: string;
  readonly ouverteLe: string;
  readonly mesures: readonly string[];
  readonly cas: readonly CasRattache[];
  readonly cloture: { readonly par: string; readonly le: string } | null;
  readonly courbe: readonly PointCourbe[];
  /** Système maison d'origine d'une éclosion reprise (ST-50) ; null pour une éclosion ouverte dans la plateforme. */
  readonly reprisDe: string | null;
}

/** Regroupement à investiguer (CA-1) : jamais une éclosion, seulement une proposition. */
export interface Signal {
  readonly programmeId: string;
  readonly seuil: number;
  readonly fenetreJours: number;
  readonly installationId: string;
  readonly cas: readonly string[];
}

export interface NouvelleEclosion {
  readonly numero: string;
  readonly categorieId: string;
  readonly agentId: string;
  readonly debut: string;
  readonly lieux: readonly string[];
  readonly mesures: readonly string[];
}

export interface Perimetre {
  readonly lieux: readonly string[];
  readonly mesures: readonly string[];
}

export interface Rattachement {
  readonly casId: string;
  readonly justification: string;
}

/** Cas de surveillance proposé au rattachement. */
export interface CasCandidat {
  readonly id: string;
  readonly programmeId: string;
  readonly installationId: string | null;
  readonly debut: string;
}

export interface InstallationEclosion {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface Page<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
  /** Nombre d'éléments de toutes les pages (indicateurs des maquettes). */
  readonly total: number;
}
