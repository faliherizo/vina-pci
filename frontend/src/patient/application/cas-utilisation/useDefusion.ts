import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import { usePatientGateway } from "./usePatientGateway";

interface Demande {
  readonly fusion: string;
  readonly motif: string;
}

/** Défusion (ST-38, R-6) : rafraîchit toutes les données patient du tenant, la recherche retrouvant le dossier rendu. */
export function useDefusion(patient: string): UseMutationResult<void, Error, Demande> {
  const gateway = usePatientGateway();
  const session = useSession();
  const client = useQueryClient();
  return useMutation({
    mutationFn: (demande: Demande) => gateway.defusionner(patient, demande.fusion, demande.motif),
    onSuccess: () => client.invalidateQueries({ queryKey: ["patient", session.locataire()] }),
  });
}
