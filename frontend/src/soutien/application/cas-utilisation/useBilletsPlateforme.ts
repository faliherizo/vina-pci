import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Billet, FiltresBillets, PageBillets, Priorite, ReponseEditeur, StatutFinal, SyntheseBillets } from "../../domaine/modele/Billet";
import { clesBilletsPlateforme } from "../cle/clesSoutien";
import type { BilletsPlateformeGateway } from "../port/BilletsPlateformeGateway";

const CAPTURE = "capture";

export const ContexteBilletsPlateforme = createContext<BilletsPlateformeGateway | null>(null);

export function useBilletsPlateformeGateway(): BilletsPlateformeGateway {
  const gateway = useContext(ContexteBilletsPlateforme);
  if (gateway === null) throw new Error("ContexteBilletsPlateforme absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

/** Les actions de traitement sont cachées sans `plateforme.soutien.traiter` ; le serveur les refuse de toute façon. */
export function usePeutTraiterBillets(): boolean {
  return useSession().permissionsPlateforme().includes("plateforme.soutien.traiter");
}

export function useFileBillets(filtres: FiltresBillets, page: number): UseQueryResult<PageBillets> {
  const gateway = useBilletsPlateformeGateway();
  return useQuery({ queryKey: clesBilletsPlateforme.file(filtres, page), queryFn: () => gateway.file(filtres, page) });
}

export function useSyntheseBillets(): UseQueryResult<SyntheseBillets> {
  const gateway = useBilletsPlateformeGateway();
  return useQuery({ queryKey: clesBilletsPlateforme.synthese(), queryFn: () => gateway.synthese() });
}

export function useBilletPlateforme(id: string): UseQueryResult<Billet> {
  const gateway = useBilletsPlateformeGateway();
  return useQuery({ queryKey: clesBilletsPlateforme.billet(id), queryFn: () => gateway.billet(id) });
}

/** Capture chargée seulement à la demande : chaque lecture est consignée et montrée au demandeur. */
export function useCaptureBillet(id: string, estDemandee: boolean): UseQueryResult<string> {
  const gateway = useBilletsPlateformeGateway();
  const client = useQueryClient();
  return useQuery({ queryKey: [...clesBilletsPlateforme.billet(id), CAPTURE], enabled: estDemandee, staleTime: Infinity,
    queryFn: async () => {
      const adresse = await gateway.capture(id);
      await client.invalidateQueries({ queryKey: clesBilletsPlateforme.billet(id), exact: true });
      return adresse;
    } });
}

/** Une capture déjà affichée n'est jamais relue d'office : chaque lecture serait consignée. */
function useInvalidationFile(): () => Promise<void> {
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesBilletsPlateforme.tout(), predicate: (requete) => requete.queryKey.at(-1) !== CAPTURE });
}

export function useRepondreAuDemandeur(id: string): UseMutationResult<void, Error, ReponseEditeur> {
  const gateway = useBilletsPlateformeGateway();
  const invalider = useInvalidationFile();
  return useMutation({ mutationFn: (reponse: ReponseEditeur) => gateway.repondreAuDemandeur(id, reponse), onSuccess: invalider });
}

export function useReclasserBillet(id: string): UseMutationResult<void, Error, Priorite> {
  const gateway = useBilletsPlateformeGateway();
  const invalider = useInvalidationFile();
  return useMutation({ mutationFn: (priorite: Priorite) => gateway.reclasser(id, priorite), onSuccess: invalider });
}

export function useChangerStatutBillet(id: string): UseMutationResult<void, Error, StatutFinal> {
  const gateway = useBilletsPlateformeGateway();
  const invalider = useInvalidationFile();
  return useMutation({ mutationFn: (statut: StatutFinal) => gateway.changerStatut(id, statut), onSuccess: invalider });
}
