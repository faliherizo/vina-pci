import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Billet, NouveauBillet, PageBillets } from "../../domaine/modele/Billet";
import { clesSoutien } from "../cle/clesSoutien";
import type { SoutienGateway } from "../port/SoutienGateway";

export const ContexteSoutien = createContext<SoutienGateway | null>(null);

export function useSoutienGateway(): SoutienGateway {
  const gateway = useContext(ContexteSoutien);
  if (gateway === null) throw new Error("ContexteSoutien absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

export function useMesBillets(page: number): UseQueryResult<PageBillets> {
  const gateway = useSoutienGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesSoutien.mesBillets(locataire, page), queryFn: () => gateway.mesBillets(page) });
}

export function useMonBillet(id: string): UseQueryResult<Billet> {
  const gateway = useSoutienGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesSoutien.monBillet(locataire, id), queryFn: () => gateway.monBillet(id) });
}

/** Capture du billet, lue seulement à la demande du demandeur. */
export function useMaCapture(id: string, estDemandee: boolean): UseQueryResult<string> {
  const gateway = useSoutienGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: [...clesSoutien.monBillet(locataire, id), "capture"], queryFn: () => gateway.maCapture(id),
    enabled: estDemandee });
}

function useInvalidationSoutien(): () => Promise<void> {
  const client = useQueryClient();
  const locataire = useSession().locataire();
  return () => client.invalidateQueries({ queryKey: clesSoutien.tout(locataire) });
}

export function useSignalerBillet(): UseMutationResult<string, Error, NouveauBillet> {
  const gateway = useSoutienGateway();
  const invalider = useInvalidationSoutien();
  return useMutation({ mutationFn: (nouveau: NouveauBillet) => gateway.signaler(nouveau), onSuccess: invalider });
}

export function useRepondreAuSoutien(id: string): UseMutationResult<void, Error, string> {
  const gateway = useSoutienGateway();
  const invalider = useInvalidationSoutien();
  return useMutation({ mutationFn: (texte: string) => gateway.repondreAuSoutien(id, texte), onSuccess: invalider });
}
