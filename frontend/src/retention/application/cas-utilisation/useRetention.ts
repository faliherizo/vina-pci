import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { DureesRetention, PagePurges } from "../../domaine/modele/Retention";
import { clesRetention } from "../cle/clesRetention";
import { useRetentionGateway } from "./useRetentionGateway";

export function useDureesRetention(): UseQueryResult<DureesRetention> {
  const gateway = useRetentionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesRetention.durees(session.locataire()), queryFn: () => gateway.lireDurees() });
}

export function useRegistrePurges(page: number): UseQueryResult<PagePurges> {
  const gateway = useRetentionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesRetention.purges(session.locataire(), page), queryFn: () => gateway.listerPurges(page) });
}

export function useDefinirDurees(): UseMutationResult<void, Error, Readonly<Record<string, number>>> {
  const gateway = useRetentionGateway();
  const client = useQueryClient();
  const session = useSession();
  return useMutation({ mutationFn: (durees: Readonly<Record<string, number>>) => gateway.definirDurees(durees),
    onSuccess: () => client.invalidateQueries({ queryKey: clesRetention.durees(session.locataire()) }) });
}
