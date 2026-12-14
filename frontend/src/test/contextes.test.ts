import { renderHook } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { useOrganisationGateway } from "../organisation/application/cas-utilisation/useOrganisationGateway";
import { usePatientGateway } from "../patient/application/cas-utilisation/usePatientGateway";
import { useIntegrationGateway } from "../integration/application/cas-utilisation/useIntegrationGateway";
import { useLaboratoireGateway } from "../laboratoire/application/cas-utilisation/useLaboratoireGateway";
import { useParcoursGateway } from "../parcours/application/cas-utilisation/useParcoursGateway";
import { usePrecautionGateway } from "../precaution/application/cas-utilisation/usePrecautionGateway";
import { useEclosionGateway } from "../eclosion/application/cas-utilisation/useEclosionGateway";
import { useEvenementGateway } from "../evenement/application/cas-utilisation/useEvenementGateway";
import { useConfigurationGateway } from "../configuration/application/cas-utilisation/useConfigurationGateway";
import { useAuditGateway } from "../audit/application/cas-utilisation/useAuditGateway";
import { useAnalytiqueGateway } from "../analytique/application/cas-utilisation/useAnalytiqueGateway";
import { useExpositionGateway } from "../exposition/application/cas-utilisation/useExpositionGateway";
import { useAlerteGateway } from "../alerte/application/cas-utilisation/useAlerteGateway";
import { useSurveillanceGateway } from "../surveillance/application/cas-utilisation/useSurveillanceGateway";
import { useAccesGateway } from "../identite/application/cas-utilisation/useAccesGateway";
import { useCataloguesGateway } from "../referentiel/application/cas-utilisation/useCataloguesGateway";
import { useTypesIdentifiantGateway } from "../referentiel/application/cas-utilisation/useTypesIdentifiantGateway";
import { useIncidentGateway } from "../incident/application/cas-utilisation/useIncidentGateway";
import { usePlateformeGateway } from "../locataire/application/cas-utilisation/usePlateformeGateway";
import { useArretsPlanifiesGateway } from "../locataire/application/cas-utilisation/useArretsPlanifies";
import { usePortabiliteGateway } from "../portabilite/application/cas-utilisation/usePortabiliteGateway";
import { useRetentionGateway } from "../retention/application/cas-utilisation/useRetentionGateway";
import { useConnexionGateway } from "../identite/application/cas-utilisation/useConnexionGateway";
import { useFournisseurIdentite } from "../identite/application/cas-utilisation/useFournisseurIdentite";
import { useTransmissionGateway } from "../transmission/application/cas-utilisation/useTransmissionGateway";
import { useMortaliteGateway } from "../mortalite/application/cas-utilisation/useMortaliteGateway";
import { useNotificationGateway } from "../notification/application/cas-utilisation/useNotificationGateway";
import { useAvisGateway } from "../notification/application/cas-utilisation/useAvis";
import { useExtractionGateway } from "../extraction/application/cas-utilisation/useExtraction";
import { useComptesOdbcGateway } from "../extraction/application/cas-utilisation/useComptesOdbc";
import { useSession } from "../commun/application/cas-utilisation/useSession";
import { useSoutienGateway } from "../soutien/application/cas-utilisation/useSoutien";
import { useBilletsPlateformeGateway } from "../soutien/application/cas-utilisation/useBilletsPlateforme";
import { useCaptureEcran } from "../soutien/application/cas-utilisation/useCaptureEcran";

describe("contextes de composition", () => {
  it.each([["session", useSession], ["patients", usePatientGateway], ["types d'identifiant", useTypesIdentifiantGateway],
    ["organisation", useOrganisationGateway], ["catalogues", useCataloguesGateway], ["accès", useAccesGateway],
    ["intégration", useIntegrationGateway], ["laboratoire", useLaboratoireGateway], ["parcours", useParcoursGateway],
    ["précautions", usePrecautionGateway], ["surveillance", useSurveillanceGateway], ["alertes", useAlerteGateway],
    ["éclosions", useEclosionGateway],
    ["expositions", useExpositionGateway], ["analytique", useAnalytiqueGateway], ["audit", useAuditGateway], ["configuration", useConfigurationGateway], ["evenement", useEvenementGateway],
    ["notification", useNotificationGateway], ["avis", useAvisGateway], ["retention", useRetentionGateway], ["portabilite", usePortabiliteGateway], ["plateforme", usePlateformeGateway], ["arrêts planifiés", useArretsPlanifiesGateway], ["incident", useIncidentGateway], ["extraction", useExtractionGateway], ["comptes ODBC", useComptesOdbcGateway],
    ["transmission", useTransmissionGateway], ["mortalite", useMortaliteGateway],
    ["soutien", useSoutienGateway], ["billets de la plateforme", useBilletsPlateformeGateway], ["capture d'écran", useCaptureEcran],
    ["connexion", useConnexionGateway], ["fournisseur d'identité", useFournisseurIdentite]])(
    "signale l'absence du fournisseur %s", (_nom, crochet: () => unknown) => {
      // Act & Assert
      expect(() => renderHook(crochet)).toThrow(/absent/);
    });
});
