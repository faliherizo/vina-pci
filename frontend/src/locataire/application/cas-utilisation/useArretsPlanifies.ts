import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { ArretEnVigueur } from "../../domaine/modele/ArretPlanifie";
import { clesArretsPlanifies } from "../cle/clesArretsPlanifies";
import type { ArretsPlanifiesGateway } from "../port/ArretsPlanifiesGateway";

export const ContexteArretsPlanifies = createContext<ArretsPlanifiesGateway | null>(null);

/** Relecture toutes les 15 minutes : un avis publié pendant la session apparaît sans recharger la page. */
const RELECTURE_MS = 15 * 60 * 1000;

export function useArretsPlanifiesGateway(): ArretsPlanifiesGateway {
  const gateway = useContext(ContexteArretsPlanifies);
  if (gateway === null) throw new Error("ContexteArretsPlanifies absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

/** Arrêts annoncés au tenant de la session ; aucune lecture pour une session de la console (sans tenant). */
export function useArretsEnVigueur(estTenant: boolean): UseQueryResult<readonly ArretEnVigueur[]> {
  const gateway = useArretsPlanifiesGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesArretsPlanifies.enVigueur(locataire), queryFn: () => gateway.enVigueur(), enabled: estTenant,
    refetchInterval: RELECTURE_MS });
}
