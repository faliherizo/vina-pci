import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import { clesOrganisation } from "../cle/clesOrganisation";
import { useOrganisationGateway } from "./useOrganisationGateway";

/** Toute écriture invalide la structure du tenant : paramètres, clientèles proposées et unités affichées. */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const session = useSession();
  return () => client.invalidateQueries({ queryKey: clesOrganisation.tout(session.locataire()) });
}

/** Désigne le catalogue des clientèles (ST-36 b) ; `""` retire la désignation. */
export function useDesignerCatalogueClienteles(): UseMutationResult<void, Error, string> {
  const gateway = useOrganisationGateway();
  return useMutation({ mutationFn: (catalogue: string) => gateway.designerCatalogueClienteles(catalogue), onSuccess: useInvalidation() });
}

/** Clientèle choisie pour une unité ; `""` la retire. */
export interface AttributionClientele {
  readonly unite: string;
  readonly clientele: string;
}

export function useAttribuerClientele(installation: string): UseMutationResult<void, Error, AttributionClientele> {
  const gateway = useOrganisationGateway();
  return useMutation({ mutationFn: ({ unite, clientele }: AttributionClientele) => gateway.attribuerClientele(installation, unite, clientele),
    onSuccess: useInvalidation() });
}
