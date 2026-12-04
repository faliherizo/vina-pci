import type { ArretsPlanifiesGateway } from "../locataire/application/port/ArretsPlanifiesGateway";
import type { ArretEnVigueur } from "../locataire/domaine/modele/ArretPlanifie";

/** Doublure du bandeau d'arrêt (ST-41) : arrêts annoncés au tenant de la session, nombre de lectures. */
export class ArretsPlanifiesMemoire implements ArretsPlanifiesGateway {
  lectures = 0;

  constructor(public arrets: readonly ArretEnVigueur[] = []) {}

  enVigueur(): Promise<readonly ArretEnVigueur[]> {
    this.lectures += 1;
    return Promise.resolve(this.arrets);
  }
}
