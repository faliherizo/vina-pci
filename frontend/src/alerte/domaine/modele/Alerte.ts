import type { OrigineReprise } from "../../../commun/domaine/modele/OrigineReprise";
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

/** Catalogues désignés (`null` : aucun), catalogues à désigner et valeurs des catalogues désignés (ST-05). */
export interface ParametresAlerte {
  readonly catalogueAgentsId: string | null;
  readonly catalogueMotifsFinId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly agents: readonly ValeurCatalogue[];
  readonly motifsFin: readonly ValeurCatalogue[];
}

export type DesignationAlerte = Pick<ParametresAlerte, "catalogueAgentsId" | "catalogueMotifsFinId">;

/** Portage d'un patient ; `levee` nulle : actif ; `patientId` : dossier d'origine (ST-38 b). */
export interface Portage {
  readonly id: string;
  readonly patientId: string;
  readonly agentId: string;
  readonly debut: string;
  readonly casId: string | null;
  readonly declarePar: string;
  readonly levee: { readonly fin: string; readonly motifFinId: string } | null;
  /** Notes et prélèvement d'origine d'un portage repris du système maison (ST-54) ; null sinon. */
  readonly origine: OrigineReprise | null;
}

/** Alerte porteur, sans donnée nominative ; `accuse` nul : en attente. */
export interface Alerte {
  readonly id: string;
  readonly patientId: string;
  readonly agentId: string;
  readonly installationId: string;
  readonly nature: string;
  readonly moment: string;
  readonly emiseLe: string;
  readonly accuse: { readonly par: string; readonly le: string } | null;
}

export interface Page<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
  /** Nombre d'éléments de toutes les pages (indicateurs des maquettes). */
  readonly total: number;
}

/** Saisie d'un portage ; une valeur vide est refusée par l'API sur son champ. */
export interface NouveauPortage {
  readonly agentId: string;
  readonly debut: string;
}

export interface LeveePortage {
  readonly fin: string;
  readonly motifFinId: string;
}

export interface InstallationAlerte {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

/** Intervalle commun avec le patient index dans une unité (libellée `CODE — Nom`, ou son identifiant si elle est inconnue). */
export interface ExpositionContact {
  readonly unite: string;
  readonly debut: string;
  readonly fin: string;
  readonly minutes: number;
}

/** Contact d'un patient index (ST-17) : durée totale d'exposition et s'il est déjà sous suivi. */
export interface Contact {
  readonly patientId: string;
  readonly minutes: number;
  readonly estSuivi: boolean;
  readonly expositions: readonly ExpositionContact[];
}

/** Critères saisis : dates de début et de fin (incluses), durée minimale en minutes (vide : aucune). */
export interface RechercheContacts {
  readonly debut: string;
  readonly fin: string;
  readonly minutesMinimales: string;
}

/** Mise sous suivi de contacts : un portage de l'agent choisi, à compter du début, pour chaque patient. */
export interface SuiviContacts {
  readonly patients: readonly string[];
  readonly agentId: string;
  readonly debut: string;
}
