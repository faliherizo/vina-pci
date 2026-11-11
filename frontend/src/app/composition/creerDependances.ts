import type { FournisseurJeton } from "../../commun/application/port/FournisseurJeton";
import { ClientHttpFetch } from "../../commun/infrastructure/http/ClientHttpFetch";
import type { OrganisationGateway } from "../../organisation/application/port/OrganisationGateway";
import { OrganisationGatewayHttp } from "../../organisation/infrastructure/http/OrganisationGatewayHttp";
import type { PatientGateway } from "../../patient/application/port/PatientGateway";
import { PatientGatewayHttp } from "../../patient/infrastructure/http/PatientGatewayHttp";
import type { CataloguesGateway } from "../../referentiel/application/port/CataloguesGateway";
import type { TypesIdentifiantGateway } from "../../referentiel/application/port/TypesIdentifiantGateway";
import { CataloguesGatewayHttp } from "../../referentiel/infrastructure/http/CataloguesGatewayHttp";
import { TypesIdentifiantGatewayHttp } from "../../referentiel/infrastructure/http/TypesIdentifiantGatewayHttp";

/** Ports dont dépend l'interface ; seule la racine de composition choisit leurs adaptateurs (normes §2, D). */
export interface Dependances {
  readonly session: FournisseurJeton;
  readonly patients: PatientGateway;
  readonly typesIdentifiant: TypesIdentifiantGateway;
  readonly organisation: OrganisationGateway;
  readonly catalogues: CataloguesGateway;
}

export function creerDependances(session: FournisseurJeton, langue: () => string, transport: typeof fetch = fetch): Dependances {
  const http = new ClientHttpFetch(session, langue, transport);
  return {
    session,
    patients: new PatientGatewayHttp(http),
    typesIdentifiant: new TypesIdentifiantGatewayHttp(http),
    organisation: new OrganisationGatewayHttp(http),
    catalogues: new CataloguesGatewayHttp(http),
  };
}
