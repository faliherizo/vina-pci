import { skipToken, useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { ComparaisonCourbes, DemandeComparaisonCourbes } from "../../domaine/modele/Analytique";
import { clesAnalytique } from "../cle/clesAnalytique";
import { useAnalytiqueGateway } from "./useAnalytiqueGateway";

/** Courbes comparées par le serveur (ST-35) ; aucune requête tant qu'aucune comparaison n'est demandée (demande nulle). */
export function useComparaisonCourbes(demande: DemandeComparaisonCourbes | null): UseQueryResult<ComparaisonCourbes> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.comparaison(session.locataire(), demande),
    queryFn: demande === null ? skipToken : () => gateway.comparerCourbes(demande) });
}
