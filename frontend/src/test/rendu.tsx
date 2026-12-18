import { render, screen, within, type RenderResult } from "@testing-library/react";
import type { UserEvent } from "@testing-library/user-event";
import type { FournisseurIdentite } from "../identite/application/port/FournisseurIdentite";
import { FournisseurIdentiteMemoire } from "./FournisseurIdentiteMemoire";
import type { ReactElement } from "react";
import { I18nextProvider } from "react-i18next";
import { createMemoryRouter, RouterProvider } from "react-router";
import { Application } from "../app/demarrage/Application";
import { routes } from "../app/routes/routes";
import type { Session } from "../commun/application/port/Session";
import type { ConnexionGateway } from "../identite/application/port/ConnexionGateway";
import { ConnexionMemoire } from "./ConnexionMemoire";
import { SessionFactice } from "./SessionFactice";
import { creerI18n } from "../commun/i18n/configuration/creerI18n";
import type { OrganisationGateway } from "../organisation/application/port/OrganisationGateway";
import { OrganisationMemoire } from "./OrganisationMemoire";
import type { PatientGateway } from "../patient/application/port/PatientGateway";
import type { AccesGateway } from "../identite/application/port/AccesGateway";
import { AccesMemoire } from "./AccesMemoire";
import type { IntegrationGateway } from "../integration/application/port/IntegrationGateway";
import { IntegrationMemoire } from "./IntegrationMemoire";
import type { LaboratoireGateway } from "../laboratoire/application/port/LaboratoireGateway";
import { LaboratoireMemoire } from "./LaboratoireMemoire";
import type { ParcoursGateway } from "../parcours/application/port/ParcoursGateway";
import { ParcoursMemoire } from "./ParcoursMemoire";
import type { PrecautionGateway } from "../precaution/application/port/PrecautionGateway";
import { PrecautionMemoire } from "./PrecautionMemoire";
import type { AlerteGateway } from "../alerte/application/port/AlerteGateway";
import { AlerteMemoire } from "./AlerteMemoire";
import type { EclosionGateway } from "../eclosion/application/port/EclosionGateway";
import { EclosionMemoire } from "./EclosionMemoire";
import type { EvenementGateway } from "../evenement/application/port/EvenementGateway";
import { EvenementMemoire } from "./EvenementMemoire";
import type { ConfigurationGateway } from "../configuration/application/port/ConfigurationGateway";
import { ConfigurationMemoire } from "./ConfigurationMemoire";
import type { IncidentGateway } from "../incident/application/port/IncidentGateway";
import { IncidentMemoire } from "./IncidentMemoire";
import type { PlateformeGateway } from "../locataire/application/port/PlateformeGateway";
import { PlateformeMemoire } from "./PlateformeMemoire";
import type { AvisGateway } from "../notification/application/port/AvisGateway";
import { AvisMemoire } from "./AvisMemoire";
import type { ArretsPlanifiesGateway } from "../locataire/application/port/ArretsPlanifiesGateway";
import { ArretsPlanifiesMemoire } from "./ArretsPlanifiesMemoire";
import type { PortabiliteGateway } from "../portabilite/application/port/PortabiliteGateway";
import { PortabiliteMemoire } from "./PortabiliteMemoire";
import type { RetentionGateway } from "../retention/application/port/RetentionGateway";
import { RetentionMemoire } from "./RetentionMemoire";
import type { MortaliteGateway } from "../mortalite/application/port/MortaliteGateway";
import type { ExtractionGateway } from "../extraction/application/port/ExtractionGateway";
import type { ComptesOdbcGateway } from "../extraction/application/port/ComptesOdbcGateway";
import { ComptesOdbcMemoire } from "./ComptesOdbcMemoire";
import { ExtractionMemoire } from "./ExtractionMemoire";
import { MortaliteMemoire } from "./MortaliteMemoire";
import type { TransmissionGateway } from "../transmission/application/port/TransmissionGateway";
import { TransmissionMemoire } from "./TransmissionMemoire";
import type { NotificationGateway } from "../notification/application/port/NotificationGateway";
import { NotificationMemoire } from "./NotificationMemoire";
import type { AuditGateway } from "../audit/application/port/AuditGateway";
import { AuditMemoire } from "./AuditMemoire";
import type { AnalytiqueGateway } from "../analytique/application/port/AnalytiqueGateway";
import { AnalytiqueMemoire } from "./AnalytiqueMemoire";
import type { ExpositionGateway } from "../exposition/application/port/ExpositionGateway";
import { ExpositionMemoire } from "./ExpositionMemoire";
import type { SurveillanceGateway } from "../surveillance/application/port/SurveillanceGateway";
import { SurveillanceMemoire } from "./SurveillanceMemoire";
import type { CataloguesGateway } from "../referentiel/application/port/CataloguesGateway";
import type { TypesIdentifiantGateway } from "../referentiel/application/port/TypesIdentifiantGateway";
import { CataloguesMemoire } from "./CataloguesMemoire";
import { PatientMemoire } from "./PatientMemoire";
import { TypesIdentifiantMemoire } from "./TypesIdentifiantMemoire";
import type { SoutienGateway } from "../soutien/application/port/SoutienGateway";
import type { BilletsPlateformeGateway } from "../soutien/application/port/BilletsPlateformeGateway";
import type { CaptureEcran } from "../soutien/application/port/CaptureEcran";
import { CaptureEcranFactice, SoutienMemoire } from "./SoutienMemoire";
import type { Apparence } from "../commun/application/port/Apparence";
import { ApparenceMemoire } from "./ApparenceMemoire";

/** Session ouverte d'un utilisateur du tenant « tenant-a » (une instance par rendu : une déconnexion ne fuit pas d'un test à l'autre). */
export function sessionLocataire(): SessionFactice {
  return new SessionFactice({ jeton: "jeton-test", locataire: "tenant-a", portee: "locataire", permissionsPlateforme: [] });
}

/** Session d'un opérateur de la plateforme (ADR 0011), dotée de toutes les permissions de la console. */
export function sessionPlateforme(): SessionFactice {
  return new SessionFactice({ jeton: "jeton-plateforme", locataire: "", portee: "plateforme",
    permissionsPlateforme: ["plateforme.locataires.lire", "plateforme.locataires.administrer", "plateforme.locataires.detruire",
      "plateforme.offres.lire", "plateforme.offres.administrer", "plateforme.facturation.lire", "plateforme.facturation.administrer",
      "plateforme.arrets.lire", "plateforme.arrets.administrer", "plateforme.soutien.lire", "plateforme.soutien.traiter"] });
}

interface Options {
  readonly session?: Session;
  readonly connexion?: ConnexionGateway;
  readonly fournisseurIdentite?: FournisseurIdentite;
  readonly patients?: PatientGateway;
  readonly typesIdentifiant?: TypesIdentifiantGateway;
  readonly organisation?: OrganisationGateway;
  readonly catalogues?: CataloguesGateway;
  readonly acces?: AccesGateway;
  readonly integration?: IntegrationGateway;
  readonly laboratoire?: LaboratoireGateway;
  readonly parcours?: ParcoursGateway;
  readonly precaution?: PrecautionGateway;
  readonly surveillance?: SurveillanceGateway;
  readonly alerte?: AlerteGateway;
  readonly eclosion?: EclosionGateway;
  readonly exposition?: ExpositionGateway;
  readonly analytique?: AnalytiqueGateway;
  readonly audit?: AuditGateway;
  readonly configuration?: ConfigurationGateway;
  readonly evenement?: EvenementGateway;
  readonly notification?: NotificationGateway;
  readonly retention?: RetentionGateway;
  readonly transmission?: TransmissionGateway;
  readonly mortalite?: MortaliteGateway;
  readonly portabilite?: PortabiliteGateway;
  readonly plateforme?: PlateformeGateway;
  readonly arretsPlanifies?: ArretsPlanifiesGateway;
  readonly avis?: AvisGateway;
  readonly incident?: IncidentGateway;
  readonly extraction?: ExtractionGateway;
  readonly comptesOdbc?: ComptesOdbcGateway;
  readonly soutien?: SoutienGateway;
  readonly billetsPlateforme?: BilletsPlateformeGateway;
  readonly captureEcran?: CaptureEcran;
  readonly apparence?: Apparence;
  readonly langue?: string;
}

/** Doublures en mémoire par défaut, remplacées une à une par les options d'un test. */
function defauts() {
  return {
    session: sessionLocataire(), connexion: new ConnexionMemoire(), fournisseurIdentite: new FournisseurIdentiteMemoire(), patients: new PatientMemoire([]), typesIdentifiant: new TypesIdentifiantMemoire([]),
    organisation: new OrganisationMemoire(), catalogues: new CataloguesMemoire(), acces: new AccesMemoire(),
    integration: new IntegrationMemoire(), laboratoire: new LaboratoireMemoire(), parcours: new ParcoursMemoire(),
    precaution: new PrecautionMemoire(), surveillance: new SurveillanceMemoire(), alerte: new AlerteMemoire(), eclosion: new EclosionMemoire(), exposition: new ExpositionMemoire(),
    analytique: new AnalytiqueMemoire(),
    audit: new AuditMemoire(),
    configuration: new ConfigurationMemoire(),
    evenement: new EvenementMemoire(),
    notification: new NotificationMemoire(),
    retention: new RetentionMemoire(),
    transmission: new TransmissionMemoire(),
    mortalite: new MortaliteMemoire(),
    portabilite: new PortabiliteMemoire(),
    plateforme: new PlateformeMemoire(),
    arretsPlanifies: new ArretsPlanifiesMemoire(),
    avis: new AvisMemoire(),
    incident: new IncidentMemoire(),
    extraction: new ExtractionMemoire(),
    comptesOdbc: new ComptesOdbcMemoire(),
    soutien: new SoutienMemoire(),
    billetsPlateforme: new SoutienMemoire(),
    captureEcran: new CaptureEcranFactice(),
    apparence: new ApparenceMemoire(),
  };
}

/** Rend l'application complète sur une route, avec des doublures en mémoire à la place des adaptateurs HTTP. */
export function rendreRoute(chemin: string, options: Options = {}): RenderResult & { readonly routeur: ReturnType<typeof createMemoryRouter> } {
  const { langue, ...surcharges } = options;
  const dependances = { ...defauts(), ...surcharges };
  const routeur = createMemoryRouter(routes, { initialEntries: [chemin] });
  const rendu = render(
    <Application dependances={dependances} i18n={creerI18n(langue)}>
      <RouterProvider router={routeur} />
    </Application>,
  );
  return { ...rendu, routeur };
}

/** Rend un composant isolé avec les traductions (fr-CA). */
export function rendreAvecTraductions(element: ReactElement): RenderResult {
  const i18n = creerI18n();
  const rendu = render(<I18nextProvider i18n={i18n}>{element}</I18nextProvider>);
  return { ...rendu, rerender: (suivant) => { rendu.rerender(<I18nextProvider i18n={i18n}>{suivant}</I18nextProvider>); } };
}

/** Ouvre un groupe du menu principal, tous fermés à l'ouverture de l'application : l'utilisateur déplie celui du lien qu'il cherche. */
export async function ouvrirGroupe(utilisateur: UserEvent, groupe: string): Promise<void> {
  const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
  await utilisateur.click(await within(navigation).findByRole("button", { name: groupe }));
}
