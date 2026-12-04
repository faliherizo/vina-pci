import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Clientele } from "../../domaine/modele/Installation";
import { clesOrganisation } from "../cle/clesOrganisation";
import { useOrganisationGateway } from "./useOrganisationGateway";

/** Clientèles du catalogue désigné par le tenant (référentiel borné, ≤ 200), retirées comprises (ST-36 b). */
export function useClienteles(): UseQueryResult<readonly Clientele[]> {
  const gateway = useOrganisationGateway();
  const session = useSession();
  return useQuery({ queryKey: clesOrganisation.clienteles(session.locataire()), queryFn: () => gateway.listerClienteles() });
}
