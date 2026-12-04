import type { ArretEnVigueur } from "../../domaine/modele/ArretPlanifie";

/** Bandeau d'arrêt planifié du tenant de la session (ST-41, règle 5) : lu par toute session de tenant. */
export interface ArretsPlanifiesGateway {
  /** Arrêts annoncés à ce tenant, du plus proche au plus lointain. */
  enVigueur(): Promise<readonly ArretEnVigueur[]>;
}
