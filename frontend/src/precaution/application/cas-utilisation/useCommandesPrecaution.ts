import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { DesignationPrecaution, LeveePrecaution, NouvellePrecaution } from "../../domaine/modele/Precaution";
import { clesPrecaution } from "../cle/clesPrecaution";
import { usePrecautionGateway } from "./usePrecautionGateway";

function useInvalidation(cle: readonly unknown[]): () => Promise<void> {
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: cle });
}

export function useDeclarerPrecaution(patient: string): UseMutationResult<string, Error, NouvellePrecaution> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useMutation({ mutationFn: (nouvelle: NouvellePrecaution) => gateway.declarer(patient, nouvelle),
    onSuccess: useInvalidation(clesPrecaution.precautions(session.locataire(), patient)) });
}

export function useLeverPrecaution(patient: string, precaution: string): UseMutationResult<void, Error, LeveePrecaution> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useMutation({ mutationFn: (levee: LeveePrecaution) => gateway.lever(patient, precaution, levee),
    onSuccess: useInvalidation(clesPrecaution.precautions(session.locataire(), patient)) });
}

export function useDesignerPrecaution(): UseMutationResult<void, Error, DesignationPrecaution> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useMutation({ mutationFn: (designation: DesignationPrecaution) => gateway.designer(designation),
    onSuccess: useInvalidation(clesPrecaution.parametres(session.locataire())) });
}
