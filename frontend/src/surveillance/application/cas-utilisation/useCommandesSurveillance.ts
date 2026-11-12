import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Critere, NouvelleDefinition, Simulation } from "../../domaine/modele/Surveillance";
import { clesSurveillance } from "../cle/clesSurveillance";
import { useSurveillanceGateway } from "./useSurveillanceGateway";

function useInvalidation(cle: "definitions" | "parametres"): () => Promise<void> {
  const session = useSession();
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesSurveillance[cle](session.locataire()) });
}

export function useCreerDefinition(): UseMutationResult<string, Error, NouvelleDefinition> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (nouvelle: NouvelleDefinition) => gateway.creerDefinition(nouvelle),
    onSuccess: useInvalidation("definitions") });
}

export function useRediger(definition: string): UseMutationResult<number, Error, readonly Critere[]> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (criteres: readonly Critere[]) => gateway.rediger(definition, criteres),
    onSuccess: useInvalidation("definitions") });
}

export function usePublier(definition: string): UseMutationResult<void, Error, string> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (effetDu: string) => gateway.publier(definition, effetDu), onSuccess: useInvalidation("definitions") });
}

export function useSimuler(definition: string, numero: number): UseMutationResult<Simulation, Error, number> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (jours: number) => gateway.simuler(definition, numero, jours) });
}

export function useDesignerProgrammes(): UseMutationResult<void, Error, string | null> {
  const gateway = useSurveillanceGateway();
  return useMutation({ mutationFn: (catalogue: string | null) => gateway.designer(catalogue), onSuccess: useInvalidation("parametres") });
}
