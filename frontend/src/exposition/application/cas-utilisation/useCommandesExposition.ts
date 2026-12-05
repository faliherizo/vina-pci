import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Denombrement, NouvelleExposition } from "../../domaine/modele/Exposition";
import { clesExposition } from "../cle/clesExposition";
import { useExpositionGateway } from "./useExpositionGateway";

/** Toute écriture invalide les lectures du module pour ce tenant. */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const session = useSession();
  return () => client.invalidateQueries({ queryKey: clesExposition.tout(session.locataire()) });
}

export function useDeclarerExposition(patient: string): UseMutationResult<string, Error, NouvelleExposition> {
  const gateway = useExpositionGateway();
  return useMutation({ mutationFn: (nouvelle: NouvelleExposition) => gateway.declarer(patient, nouvelle), onSuccess: useInvalidation() });
}

export function useRetirerExposition(patient: string, exposition: string): UseMutationResult<void, Error, string> {
  const gateway = useExpositionGateway();
  return useMutation({ mutationFn: (fin: string) => gateway.retirer(patient, exposition, fin), onSuccess: useInvalidation() });
}

export function useDesignerTypes(): UseMutationResult<void, Error, string | null> {
  const gateway = useExpositionGateway();
  return useMutation({ mutationFn: (catalogue: string | null) => gateway.designer(catalogue), onSuccess: useInvalidation() });
}

export function useDesignerChirurgiens(): UseMutationResult<void, Error, string | null> {
  const gateway = useExpositionGateway();
  return useMutation({ mutationFn: (catalogue: string | null) => gateway.designerChirurgiens(catalogue), onSuccess: useInvalidation() });
}

export function useDefinirDenombrements(): UseMutationResult<void, Error, readonly Denombrement[]> {
  const gateway = useExpositionGateway();
  return useMutation({ mutationFn: (denombrements: readonly Denombrement[]) => gateway.definirDenombrements(denombrements),
    onSuccess: useInvalidation() });
}
