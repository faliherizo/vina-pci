import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import type { i18n } from "i18next";
import { useState, type Context, type ReactNode } from "react";
import { I18nextProvider } from "react-i18next";
import { ContexteSession } from "../../commun/application/cas-utilisation/useSession";
import { ContexteAcces } from "../../identite/application/cas-utilisation/useAccesGateway";
import { ContexteConnexion } from "../../identite/application/cas-utilisation/useConnexionGateway";
import { ContexteFournisseurIdentite } from "../../identite/application/cas-utilisation/useFournisseurIdentite";
import { ContexteIntegration } from "../../integration/application/cas-utilisation/useIntegrationGateway";
import { ContexteLaboratoire } from "../../laboratoire/application/cas-utilisation/useLaboratoireGateway";
import { ContexteParcours } from "../../parcours/application/cas-utilisation/useParcoursGateway";
import { ContextePrecaution } from "../../precaution/application/cas-utilisation/usePrecautionGateway";
import { ContexteEclosion } from "../../eclosion/application/cas-utilisation/useEclosionGateway";
import { ContexteEvenement } from "../../evenement/application/cas-utilisation/useEvenementGateway";
import { ContexteConfiguration } from "../../configuration/application/cas-utilisation/useConfigurationGateway";
import { ContexteIncident } from "../../incident/application/cas-utilisation/useIncidentGateway";
import { ContextePlateforme } from "../../locataire/application/cas-utilisation/usePlateformeGateway";
import { ContexteAvis } from "../../notification/application/cas-utilisation/useAvis";
import { ContexteExtraction } from "../../extraction/application/cas-utilisation/useExtraction";
import { ContexteComptesOdbc } from "../../extraction/application/cas-utilisation/useComptesOdbc";
import { ContexteArretsPlanifies } from "../../locataire/application/cas-utilisation/useArretsPlanifies";
import { ContextePortabilite } from "../../portabilite/application/cas-utilisation/usePortabiliteGateway";
import { ContexteRetention } from "../../retention/application/cas-utilisation/useRetentionGateway";
import { ContexteMortalite } from "../../mortalite/application/cas-utilisation/useMortaliteGateway";
import { ContexteTransmission } from "../../transmission/application/cas-utilisation/useTransmissionGateway";
import { ContexteNotification } from "../../notification/application/cas-utilisation/useNotificationGateway";
import { ContexteAudit } from "../../audit/application/cas-utilisation/useAuditGateway";
import { ContexteAnalytique } from "../../analytique/application/cas-utilisation/useAnalytiqueGateway";
import { ContexteExposition } from "../../exposition/application/cas-utilisation/useExpositionGateway";
import { ContexteAlerte } from "../../alerte/application/cas-utilisation/useAlerteGateway";
import { ContexteSurveillance } from "../../surveillance/application/cas-utilisation/useSurveillanceGateway";
import { ContexteOrganisation } from "../../organisation/application/cas-utilisation/useOrganisationGateway";
import { ContextePatient } from "../../patient/application/cas-utilisation/usePatientGateway";
import { ContexteCatalogues } from "../../referentiel/application/cas-utilisation/useCataloguesGateway";
import { ContexteTypesIdentifiant } from "../../referentiel/application/cas-utilisation/useTypesIdentifiantGateway";
import { ContexteSoutien } from "../../soutien/application/cas-utilisation/useSoutien";
import { ContexteBilletsPlateforme } from "../../soutien/application/cas-utilisation/useBilletsPlateforme";
import { ContexteCaptureEcran } from "../../soutien/application/cas-utilisation/useCaptureEcran";
import { ContexteApparence } from "../../commun/application/cas-utilisation/useApparence";
import type { Dependances } from "../composition/creerDependances";

interface Proprietes {
  readonly dependances: Dependances;
  readonly i18n: i18n;
  readonly children: ReactNode;
}

/** Enveloppe un contenu dans le fournisseur d'un contexte, avec sa dépendance (typée par le contexte). */
type Enveloppe = (contenu: ReactNode) => ReactNode;

function avec<T>(Contexte: Context<T | null>, valeur: T): Enveloppe {
  return (contenu) => <Contexte.Provider value={valeur}>{contenu}</Contexte.Provider>;
}

function enveloppes(dependances: Dependances): readonly Enveloppe[] {
  return [avec(ContexteSession, dependances.session), avec(ContextePatient, dependances.patients),
    avec(ContexteTypesIdentifiant, dependances.typesIdentifiant), avec(ContexteOrganisation, dependances.organisation),
    avec(ContexteCatalogues, dependances.catalogues), avec(ContexteAcces, dependances.acces), avec(ContexteConnexion, dependances.connexion), avec(ContexteFournisseurIdentite, dependances.fournisseurIdentite), avec(ContexteIntegration, dependances.integration),
    avec(ContexteLaboratoire, dependances.laboratoire), avec(ContexteParcours, dependances.parcours), avec(ContextePrecaution, dependances.precaution),
    avec(ContexteSurveillance, dependances.surveillance), avec(ContexteAlerte, dependances.alerte), avec(ContexteEclosion, dependances.eclosion),
    avec(ContexteExposition, dependances.exposition), avec(ContexteAnalytique, dependances.analytique), avec(ContexteAudit, dependances.audit),
    avec(ContexteConfiguration, dependances.configuration), avec(ContexteEvenement, dependances.evenement),
    avec(ContexteNotification, dependances.notification),
    avec(ContexteRetention, dependances.retention),
    avec(ContexteTransmission, dependances.transmission),
    avec(ContexteMortalite, dependances.mortalite),
    avec(ContextePortabilite, dependances.portabilite),
    avec(ContextePlateforme, dependances.plateforme),
    avec(ContexteArretsPlanifies, dependances.arretsPlanifies),
    avec(ContexteAvis, dependances.avis),
    avec(ContexteIncident, dependances.incident),
    avec(ContexteExtraction, dependances.extraction),
    avec(ContexteComptesOdbc, dependances.comptesOdbc),
    avec(ContexteSoutien, dependances.soutien),
    avec(ContexteBilletsPlateforme, dependances.billetsPlateforme),
    avec(ContexteCaptureEcran, dependances.captureEcran),
    avec(ContexteApparence, dependances.apparence)];
}

/** Injecte les ports choisis par la composition ; aucun composant ne connaît un adaptateur. */
export function Application({ dependances, i18n, children }: Proprietes) {
  const [requetes] = useState(() => new QueryClient({ defaultOptions: { queries: { retry: false } } }));
  const contenu = enveloppes(dependances).reduceRight<ReactNode>((interieur, envelopper) => envelopper(interieur), children);
  return (
    <I18nextProvider i18n={i18n}>
      <QueryClientProvider client={requetes}>{contenu}</QueryClientProvider>
    </I18nextProvider>
  );
}
