import type { AnalytiqueGateway } from "../../analytique/application/port/AnalytiqueGateway";
import { AnalytiqueGatewayHttp } from "../../analytique/infrastructure/http/AnalytiqueGatewayHttp";
import type { AlerteGateway } from "../../alerte/application/port/AlerteGateway";
import { AlerteGatewayHttp } from "../../alerte/infrastructure/http/AlerteGatewayHttp";
import type { EclosionGateway } from "../../eclosion/application/port/EclosionGateway";
import { EclosionGatewayHttp } from "../../eclosion/infrastructure/http/EclosionGatewayHttp";
import type { ExpositionGateway } from "../../exposition/application/port/ExpositionGateway";
import { ExpositionGatewayHttp } from "../../exposition/infrastructure/http/ExpositionGatewayHttp";
import type { FournisseurJeton } from "../../commun/application/port/FournisseurJeton";
import { ClientHttpFetch } from "../../commun/infrastructure/http/ClientHttpFetch";
import type { AccesGateway } from "../../identite/application/port/AccesGateway";
import { AccesGatewayHttp } from "../../identite/infrastructure/http/AccesGatewayHttp";
import type { IntegrationGateway } from "../../integration/application/port/IntegrationGateway";
import { IntegrationGatewayHttp } from "../../integration/infrastructure/http/IntegrationGatewayHttp";
import type { LaboratoireGateway } from "../../laboratoire/application/port/LaboratoireGateway";
import { LaboratoireGatewayHttp } from "../../laboratoire/infrastructure/http/LaboratoireGatewayHttp";
import type { ParcoursGateway } from "../../parcours/application/port/ParcoursGateway";
import { ParcoursGatewayHttp } from "../../parcours/infrastructure/http/ParcoursGatewayHttp";
import type { PrecautionGateway } from "../../precaution/application/port/PrecautionGateway";
import { PrecautionGatewayHttp } from "../../precaution/infrastructure/http/PrecautionGatewayHttp";
import type { SurveillanceGateway } from "../../surveillance/application/port/SurveillanceGateway";
import { SurveillanceGatewayHttp } from "../../surveillance/infrastructure/http/SurveillanceGatewayHttp";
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
  readonly acces: AccesGateway;
  readonly integration: IntegrationGateway;
  readonly laboratoire: LaboratoireGateway;
  readonly parcours: ParcoursGateway;
  readonly precaution: PrecautionGateway;
  readonly surveillance: SurveillanceGateway;
  readonly alerte: AlerteGateway;
  readonly eclosion: EclosionGateway;
  readonly exposition: ExpositionGateway;
  readonly analytique: AnalytiqueGateway;
}

export function creerDependances(session: FournisseurJeton, langue: () => string, transport: typeof fetch = fetch): Dependances {
  const http = new ClientHttpFetch(session, langue, transport);
  return {
    session,
    patients: new PatientGatewayHttp(http),
    typesIdentifiant: new TypesIdentifiantGatewayHttp(http),
    organisation: new OrganisationGatewayHttp(http),
    catalogues: new CataloguesGatewayHttp(http),
    acces: new AccesGatewayHttp(http),
    integration: new IntegrationGatewayHttp(http),
    laboratoire: new LaboratoireGatewayHttp(http),
    parcours: new ParcoursGatewayHttp(http),
    precaution: new PrecautionGatewayHttp(http),
    surveillance: new SurveillanceGatewayHttp(http),
    alerte: new AlerteGatewayHttp(http),
    eclosion: new EclosionGatewayHttp(http),
    exposition: new ExpositionGatewayHttp(http),
    analytique: new AnalytiqueGatewayHttp(http),
  };
}
