import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { PageAvis } from "../../domaine/modele/Avis";
import { clesNotification } from "../cle/clesNotification";
import type { AvisGateway } from "../port/AvisGateway";

export const ContexteAvis = createContext<AvisGateway | null>(null);

/** Le compteur est relu toutes les 2 minutes : un avis émis pendant la session apparaît sans recharger la page. */
const RELECTURE_MS = 2 * 60 * 1000;

export function useAvisGateway(): AvisGateway {
  const gateway = useContext(ContexteAvis);
  if (gateway === null) throw new Error("ContexteAvis absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

/** Nombre d'avis non lus ; aucune lecture pour une session de la console (sans tenant). */
export function useAvisNonLus(estTenant: boolean): UseQueryResult<number> {
  const gateway = useAvisGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesNotification.nonLus(locataire), queryFn: () => gateway.nonLus(), enabled: estTenant,
    refetchInterval: RELECTURE_MS });
}

export function useListeAvis(page: number): UseQueryResult<PageAvis> {
  const gateway = useAvisGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesNotification.pageAvis(locataire, page), queryFn: () => gateway.lister(page) });
}

/** Lecture d'un avis (identifiant) ou de tous (`null`) ; liste et compteur sont relus ensuite. */
export function useLectureAvis(): UseMutationResult<void, Error, string | null> {
  const gateway = useAvisGateway();
  const client = useQueryClient();
  const locataire = useSession().locataire();
  return useMutation({ mutationFn: (avis: string | null) => (avis === null ? gateway.toutLire() : gateway.lire(avis)),
    onSuccess: () => client.invalidateQueries({ queryKey: clesNotification.avis(locataire) }) });
}
