import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import type { i18n } from "i18next";
import { useState, type ReactNode } from "react";
import { I18nextProvider } from "react-i18next";
import { ContexteSession } from "../../commun/application/cas-utilisation/useSession";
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
                <ContexteCatalogues.Provider value={dependances.catalogues}>{children}</ContexteCatalogues.Provider>
              </ContexteOrganisation.Provider>
            </ContexteTypesIdentifiant.Provider>
          </ContextePatient.Provider>
        </ContexteSession.Provider>
      </QueryClientProvider>
    </I18nextProvider>
  );
}
