import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { CleEmise, NouvelleCle, PageClesExtraction } from "../../domaine/modele/CleExtraction";
import { clesExtraction } from "../cle/clesExtraction";
import type { ExtractionGateway } from "../port/ExtractionGateway";

export const ContexteExtraction = createContext<ExtractionGateway | null>(null);

export function useExtractionGateway(): ExtractionGateway {
  const gateway = useContext(ContexteExtraction);
  if (gateway === null) throw new Error("ContexteExtraction absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

export function useClesExtraction(page: number): UseQueryResult<PageClesExtraction> {
  const gateway = useExtractionGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesExtraction.page(locataire, page), queryFn: () => gateway.lister(page) });
}

/** Toute écriture relit la liste des clés de ce tenant. */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const locataire = useSession().locataire();
  return () => client.invalidateQueries({ queryKey: clesExtraction.tout(locataire) });
}

export function useEmettreCle(): UseMutationResult<CleEmise, Error, NouvelleCle> {
  const gateway = useExtractionGateway();
  // gcTime 0 : la clé remise une seule fois ne séjourne pas dans le cache des mutations une fois la modale fermée.
  return useMutation({ mutationFn: (nouvelle: NouvelleCle) => gateway.emettre(nouvelle), onSuccess: useInvalidation(), gcTime: 0 });
}

export function useRevoquerCle(cle: string): UseMutationResult<void, Error, void> {
  const gateway = useExtractionGateway();
  return useMutation({ mutationFn: () => gateway.revoquer(cle), onSuccess: useInvalidation() });
}
