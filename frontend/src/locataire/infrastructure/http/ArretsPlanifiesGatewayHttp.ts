import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ArretsPlanifiesGateway } from "../../application/port/ArretsPlanifiesGateway";
import type { ArretEnVigueur } from "../../domaine/modele/ArretPlanifie";

export class ArretsPlanifiesGatewayHttp implements ArretsPlanifiesGateway {
  constructor(private readonly http: ClientHttp) {}

  enVigueur(): Promise<readonly ArretEnVigueur[]> {
    return this.http.lire<readonly ArretEnVigueur[]>("/api/v1/arrets-planifies");
  }
}
