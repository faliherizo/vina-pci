import type { AnalytiqueGateway } from "../../analytique/application/port/AnalytiqueGateway";
import { sha256 } from "../../commun/domaine/regle/sha256";
import { AnalytiqueGatewayHttp } from "../../analytique/infrastructure/http/AnalytiqueGatewayHttp";
import type { EvenementGateway } from "../../evenement/application/port/EvenementGateway";
import type { IncidentGateway } from "../../incident/application/port/IncidentGateway";
import { IncidentGatewayHttp } from "../../incident/infrastructure/http/IncidentGatewayHttp";
import type { PlateformeGateway } from "../../locataire/application/port/PlateformeGateway";
import { PlateformeGatewayHttp } from "../../locataire/infrastructure/http/PlateformeGatewayHttp";
import type { AvisGateway } from "../../notification/application/port/AvisGateway";
import { AvisGatewayHttp } from "../../notification/infrastructure/http/AvisGatewayHttp";
import type { ExtractionGateway } from "../../extraction/application/port/ExtractionGateway";
import { ExtractionGatewayHttp } from "../../extraction/infrastructure/http/ExtractionGatewayHttp";
import type { ComptesOdbcGateway } from "../../extraction/application/port/ComptesOdbcGateway";
import { ComptesOdbcGatewayHttp } from "../../extraction/infrastructure/http/ComptesOdbcGatewayHttp";
import type { ArretsPlanifiesGateway } from "../../locataire/application/port/ArretsPlanifiesGateway";
import { ArretsPlanifiesGatewayHttp } from "../../locataire/infrastructure/http/ArretsPlanifiesGatewayHttp";
import type { PortabiliteGateway } from "../../portabilite/application/port/PortabiliteGateway";
import { PortabiliteGatewayHttp } from "../../portabilite/infrastructure/http/PortabiliteGatewayHttp";
import type { RetentionGateway } from "../../retention/application/port/RetentionGateway";
import type { MortaliteGateway } from "../../mortalite/application/port/MortaliteGateway";
import { MortaliteGatewayHttp } from "../../mortalite/infrastructure/http/MortaliteGatewayHttp";
import type { TransmissionGateway } from "../../transmission/application/port/TransmissionGateway";
import { TransmissionGatewayHttp } from "../../transmission/infrastructure/http/TransmissionGatewayHttp";
import { RetentionGatewayHttp } from "../../retention/infrastructure/http/RetentionGatewayHttp";
import type { NotificationGateway } from "../../notification/application/port/NotificationGateway";
import { NotificationGatewayHttp } from "../../notification/infrastructure/http/NotificationGatewayHttp";
import { EvenementGatewayHttp } from "../../evenement/infrastructure/http/EvenementGatewayHttp";
import type { ConfigurationGateway } from "../../configuration/application/port/ConfigurationGateway";
import { ConfigurationGatewayHttp } from "../../configuration/infrastructure/http/ConfigurationGatewayHttp";
import type { AuditGateway } from "../../audit/application/port/AuditGateway";
import { AuditGatewayHttp } from "../../audit/infrastructure/http/AuditGatewayHttp";
import type { AlerteGateway } from "../../alerte/application/port/AlerteGateway";
import { AlerteGatewayHttp } from "../../alerte/infrastructure/http/AlerteGatewayHttp";
import type { EclosionGateway } from "../../eclosion/application/port/EclosionGateway";
import { EclosionGatewayHttp } from "../../eclosion/infrastructure/http/EclosionGatewayHttp";
import type { ExpositionGateway } from "../../exposition/application/port/ExpositionGateway";
import { ExpositionGatewayHttp } from "../../exposition/infrastructure/http/ExpositionGatewayHttp";
import type { Session } from "../../commun/application/port/Session";
import { ClientHttpFetch } from "../../commun/infrastructure/http/ClientHttpFetch";
import type { AccesGateway } from "../../identite/application/port/AccesGateway";
import type { ConnexionGateway } from "../../identite/application/port/ConnexionGateway";
import { ConnexionGatewayHttp } from "../../identite/infrastructure/http/ConnexionGatewayHttp";
import type { FournisseurIdentite } from "../../identite/application/port/FournisseurIdentite";
import { FournisseurIdentiteHttp } from "../../identite/infrastructure/http/FournisseurIdentiteHttp";
import { soumissionFormulaire } from "../../identite/infrastructure/http/SoumissionFormulaireHttp";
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
import type { SoutienGateway } from "../../soutien/application/port/SoutienGateway";
import type { BilletsPlateformeGateway } from "../../soutien/application/port/BilletsPlateformeGateway";
import type { CaptureEcran } from "../../soutien/application/port/CaptureEcran";
import type { Apparence } from "../../commun/application/port/Apparence";
import { ApparenceNavigateur } from "../../commun/infrastructure/navigateur/ApparenceNavigateur";
import { SoutienGatewayHttp } from "../../soutien/infrastructure/http/SoutienGatewayHttp";
import { BilletsPlateformeGatewayHttp } from "../../soutien/infrastructure/http/BilletsPlateformeGatewayHttp";
import { CaptureEcranNavigateur } from "../../soutien/infrastructure/navigateur/CaptureEcranNavigateur";
import type { CataloguesGateway } from "../../referentiel/application/port/CataloguesGateway";
import type { TypesIdentifiantGateway } from "../../referentiel/application/port/TypesIdentifiantGateway";
import { CataloguesGatewayHttp } from "../../referentiel/infrastructure/http/CataloguesGatewayHttp";
import { TypesIdentifiantGatewayHttp } from "../../referentiel/infrastructure/http/TypesIdentifiantGatewayHttp";

/** Ports dont dépend l'interface ; seule la racine de composition choisit leurs adaptateurs (normes §2, D). */
export interface Dependances {
  readonly session: Session;
  readonly connexion: ConnexionGateway;
  /** Fournisseur d'identité de l'organisation (ST-14, ADR 0026). */
  readonly fournisseurIdentite: FournisseurIdentite;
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
  readonly audit: AuditGateway;
  readonly configuration: ConfigurationGateway;
  readonly evenement: EvenementGateway;
  readonly notification: NotificationGateway;
  readonly retention: RetentionGateway;
  readonly transmission: TransmissionGateway;
  readonly mortalite: MortaliteGateway;
  readonly portabilite: PortabiliteGateway;
  readonly plateforme: PlateformeGateway;
  /** Bandeau d'arrêt planifié du tenant (ST-41). */
  readonly arretsPlanifies: ArretsPlanifiesGateway;
  /** Avis dans l'application de l'utilisateur (ST-32). */
  readonly avis: AvisGateway;
  /** Clés d'extraction pour Excel et Power BI (ST-45, ADR 0049). */
  readonly extraction: ExtractionGateway;
  /** Comptes ODBC du tenant sur le schéma de rapports dé-identifié (ST-74, ADR 0064). */
  readonly comptesOdbc: ComptesOdbcGateway;
  readonly incident: IncidentGateway;
  /** Billets de soutien du demandeur, file de l'éditeur et capture de l'écran (ST-68, ADR 0060). */
  readonly soutien: SoutienGateway;
  readonly billetsPlateforme: BilletsPlateformeGateway;
  readonly captureEcran: CaptureEcran;
  readonly apparence: Apparence;
}

export function creerDependances(session: Session, langue: () => string, transport: typeof fetch = fetch): Dependances {
  const http = new ClientHttpFetch(session, langue, transport);
  return {
    session,
    patients: new PatientGatewayHttp(http),
    typesIdentifiant: new TypesIdentifiantGatewayHttp(http),
    organisation: new OrganisationGatewayHttp(http),
    catalogues: new CataloguesGatewayHttp(http),
    acces: new AccesGatewayHttp(http),
    connexion: new ConnexionGatewayHttp(http),
    fournisseurIdentite: fournisseurIdentite(),
    integration: new IntegrationGatewayHttp(http),
    laboratoire: new LaboratoireGatewayHttp(http),
    parcours: new ParcoursGatewayHttp(http),
    precaution: new PrecautionGatewayHttp(http),
    surveillance: new SurveillanceGatewayHttp(http),
    alerte: new AlerteGatewayHttp(http),
    eclosion: new EclosionGatewayHttp(http),
    exposition: new ExpositionGatewayHttp(http),
    analytique: new AnalytiqueGatewayHttp(http),
    audit: new AuditGatewayHttp(http),
    configuration: new ConfigurationGatewayHttp(http),
    evenement: new EvenementGatewayHttp(http),
    notification: new NotificationGatewayHttp(http),
    retention: new RetentionGatewayHttp(http),
    transmission: new TransmissionGatewayHttp(http),
    mortalite: new MortaliteGatewayHttp(http),
    portabilite: new PortabiliteGatewayHttp(http),
    plateforme: new PlateformeGatewayHttp(http),
    arretsPlanifies: new ArretsPlanifiesGatewayHttp(http),
    avis: new AvisGatewayHttp(http),
    extraction: new ExtractionGatewayHttp(http),
    comptesOdbc: new ComptesOdbcGatewayHttp(http),
    incident: new IncidentGatewayHttp(http),
    soutien: new SoutienGatewayHttp(http),
    billetsPlateforme: new BilletsPlateformeGatewayHttp(http),
    captureEcran: new CaptureEcranNavigateur(document),
    apparence: apparenceDuNavigateur(),
  };
}

/**
 * Royaume et client du fournisseur d'identité (ST-14), servis sous /oidc par la même origine ; valeurs de construction du client. Le
 * domaine des organisations (ST-64) est une valeur du palier, posée dans la page par le serveur qui la sert.
 */
function fournisseurIdentite(): FournisseurIdentite {
  const royaume: unknown = import.meta.env["VITE_OIDC_ROYAUME"];
  const client: unknown = import.meta.env["VITE_OIDC_CLIENT"];
  const parDefaut: unknown = import.meta.env["VITE_CONNEXION_PAR_DEFAUT"];
  return new FournisseurIdentiteHttp(window.location.origin, typeof royaume === "string" ? royaume : "pci-demo",
    typeof client === "string" ? client : "pci-web", { stockage: sessionStorage, transport: (adresse, options) => fetch(adresse, options),
      soumettre: soumissionFormulaire(document),
      crypto: { aleatoire: (octets) => crypto.getRandomValues(new Uint8Array(octets)),
        sha256: (texte) => Promise.resolve(sha256(texte)) },
      domaineOrganisations: document.querySelector('meta[name="pci-domaine-organisations"]')?.getAttribute("content") ?? "",
      estConsoleParDefaut: parDefaut === "console" });
}

/** Thème du poste (ST-78) : `matchMedia` manque à certains navigateurs embarqués, l'appareil y est tenu pour clair. */
function apparenceDuNavigateur(): ApparenceNavigateur {
  const media = typeof window.matchMedia === "function" ? (requete: string) => window.matchMedia(requete) : undefined;
  return new ApparenceNavigateur(localStorage, document.documentElement, media);
}
