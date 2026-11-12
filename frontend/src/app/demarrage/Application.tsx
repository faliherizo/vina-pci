import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import type { i18n } from "i18next";
import { useState, type ReactNode } from "react";
import { I18nextProvider } from "react-i18next";
import { ContexteSession } from "../../commun/application/cas-utilisation/useSession";
import { ContexteAcces } from "../../identite/application/cas-utilisation/useAccesGateway";
import { ContexteIntegration } from "../../integration/application/cas-utilisation/useIntegrationGateway";
import { ContexteLaboratoire } from "../../laboratoire/application/cas-utilisation/useLaboratoireGateway";
import { ContexteParcours } from "../../parcours/application/cas-utilisation/useParcoursGateway";
import { ContextePrecaution } from "../../precaution/application/cas-utilisation/usePrecautionGateway";
import { ContexteEclosion } from "../../eclosion/application/cas-utilisation/useEclosionGateway";
import { ContexteAnalytique } from "../../analytique/application/cas-utilisation/useAnalytiqueGateway";
import { ContexteExposition } from "../../exposition/application/cas-utilisation/useExpositionGateway";
import { ContexteAlerte } from "../../alerte/application/cas-utilisation/useAlerteGateway";
import { ContexteSurveillance } from "../../surveillance/application/cas-utilisation/useSurveillanceGateway";
import { ContexteOrganisation } from "../../organisation/application/cas-utilisation/useOrganisationGateway";
import { ContextePatient } from "../../patient/application/cas-utilisation/usePatientGateway";
import { ContexteCatalogues } from "../../referentiel/application/cas-utilisation/useCataloguesGateway";
import { ContexteTypesIdentifiant } from "../../referentiel/application/cas-utilisation/useTypesIdentifiantGateway";
import type { Dependances } from "../composition/creerDependances";

interface Proprietes {
  readonly dependances: Dependances;
  readonly i18n: i18n;
  readonly children: ReactNode;
}

/** Injecte les ports choisis par la composition ; aucun composant ne connaît un adaptateur. */
export function Application({ dependances, i18n, children }: Proprietes) {
  const [requetes] = useState(() => new QueryClient({ defaultOptions: { queries: { retry: false } } }));
  return (
    <I18nextProvider i18n={i18n}>
      <QueryClientProvider client={requetes}>
        <ContexteSession.Provider value={dependances.session}>
          <ContextePatient.Provider value={dependances.patients}>
            <ContexteTypesIdentifiant.Provider value={dependances.typesIdentifiant}>
              <ContexteOrganisation.Provider value={dependances.organisation}>
                <ContexteCatalogues.Provider value={dependances.catalogues}>
                  <ContexteAcces.Provider value={dependances.acces}>
                    <ContexteIntegration.Provider value={dependances.integration}>
                      <ContexteLaboratoire.Provider value={dependances.laboratoire}>
                        <ContexteParcours.Provider value={dependances.parcours}>
                          <ContextePrecaution.Provider value={dependances.precaution}>
                            <ContexteSurveillance.Provider value={dependances.surveillance}>
                              <ContexteAlerte.Provider value={dependances.alerte}>
                                <ContexteEclosion.Provider value={dependances.eclosion}>
                                  <ContexteExposition.Provider value={dependances.exposition}>
                                    <ContexteAnalytique.Provider value={dependances.analytique}>{children}</ContexteAnalytique.Provider>
                                  </ContexteExposition.Provider>
                                </ContexteEclosion.Provider>
                              </ContexteAlerte.Provider>
                            </ContexteSurveillance.Provider>
                          </ContextePrecaution.Provider>
                        </ContexteParcours.Provider>
                      </ContexteLaboratoire.Provider>
                    </ContexteIntegration.Provider>
                  </ContexteAcces.Provider>
                </ContexteCatalogues.Provider>
              </ContexteOrganisation.Provider>
            </ContexteTypesIdentifiant.Provider>
          </ContextePatient.Provider>
        </ContexteSession.Provider>
      </QueryClientProvider>
    </I18nextProvider>
  );
}
