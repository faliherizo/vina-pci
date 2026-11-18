import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Designation, PageTransmissions, ReferentielDesignation } from "../../domaine/modele/Transmission";
import { clesTransmission } from "../cle/clesTransmission";
import { useTransmissionGateway } from "./useTransmissionGateway";

export function useReferentielDesignation(): UseQueryResult<ReferentielDesignation> {
  const gateway = useTransmissionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesTransmission.referentiel(session.locataire()), queryFn: () => gateway.lireReferentiel() });
}

export function useDesignation(): UseQueryResult<Designation> {
  const gateway = useTransmissionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesTransmission.designation(session.locataire()), queryFn: () => gateway.lireDesignation() });
}

export function useFileTransmissions(page: number): UseQueryResult<PageTransmissions> {
  const gateway = useTransmissionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesTransmission.file(session.locataire(), page), queryFn: () => gateway.listerTransmissions(page) });
}

export function useDefinirDesignation(): UseMutationResult<void, Error, Designation> {
  const gateway = useTransmissionGateway();
  const client = useQueryClient();
  const session = useSession();
  return useMutation({ mutationFn: (designation: Designation) => gateway.definirDesignation(designation),
    onSuccess: () => client.invalidateQueries({ queryKey: clesTransmission.designation(session.locataire()) }) });
}
