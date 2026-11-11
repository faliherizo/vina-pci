import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { NouveauConnecteur } from "../../domaine/modele/Integration";
import { clesIntegration } from "../cle/clesIntegration";
import { useIntegrationGateway } from "./useIntegrationGateway";

function useInvalidation(): () => Promise<void> {
  const session = useSession();
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesIntegration.connecteurs(session.locataire()) });
}

export function useCreerConnecteur(): UseMutationResult<string, Error, NouveauConnecteur> {
  const gateway = useIntegrationGateway();
  return useMutation({ mutationFn: (nouveau: NouveauConnecteur) => gateway.creerConnecteur(nouveau), onSuccess: useInvalidation() });
}

export function useChangerEtatConnecteur(): UseMutationResult<void, Error, { readonly connecteur: string; readonly actif: boolean }> {
  const gateway = useIntegrationGateway();
  return useMutation({ mutationFn: ({ connecteur, actif }) => gateway.changerEtat(connecteur, actif), onSuccess: useInvalidation() });
}
