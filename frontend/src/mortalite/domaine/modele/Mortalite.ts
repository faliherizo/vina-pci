/** Imputabilité d'un décès (ST-22, H-3) : revue de mortalité usuelle en PCI ; « indéterminée » par défaut à l'écran. */
export const IMPUTABILITES = ["ATTRIBUABLE", "CONTRIBUTIVE", "NON_LIEE", "INDETERMINEE"] as const;

export const IMPUTABILITE_PAR_DEFAUT = "INDETERMINEE";

/** Décès actif d'un patient (ST-22, H-2) : au plus un par patient. */
export interface Deces {
  readonly id: string;
  readonly patientId: string;
  readonly installationId: string;
  readonly date: string;
  readonly cause: string;
  readonly imputabilite: string;
  readonly declarePar: string;
  readonly declareLe: string;
}

export interface NouveauDeces {
  readonly installationId: string;
  readonly date: string;
  readonly cause: string;
  readonly imputabilite: string;
}

/** Portage actif le jour du décès (H-6). */
export interface PortageAuDeces {
  readonly agentId: string;
  readonly debut: string;
}

/** Cas du patient débuté dans les 30 jours précédant le décès (H-5). */
export interface DiagnosticAuDeces {
  readonly casId: string;
  readonly programmeId: string;
  readonly debut: string;
  readonly estNosocomial: boolean;
}

export interface LigneMortalite {
  readonly deces: Deces;
  readonly portages: readonly PortageAuDeces[];
  readonly diagnostics: readonly DiagnosticAuDeces[];
  readonly estAssocie: boolean;
}

/** Totaux de toute la période, pas seulement de la page (règle 4). */
export interface TotauxMortalite {
  readonly deces: number;
  readonly associes: number;
  readonly attribuables: number;
}

export interface RapportMortalite {
  readonly totaux: TotauxMortalite;
  readonly elements: readonly LigneMortalite[];
  readonly page: number;
  readonly totalPages: number;
}

/** Critères du rapport ; une installation vide : toutes celles de la portée. */
export interface CriteresRapportMortalite {
  readonly debut: string;
  readonly fin: string;
  readonly installationId: string;
  readonly page: number;
}

export interface InstallationMortalite {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

/** Valeur d'un catalogue du tenant (agent, programme), pour libeller une ligne du rapport. */
export interface ValeurLibellee {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}
