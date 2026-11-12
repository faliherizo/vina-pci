import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Evenement, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page } from "../../domaine/modele/Evenement";
import { clesEvenement } from "../cle/clesEvenement";
import { useEvenementGateway } from "./useEvenementGateway";

export function useEvenementsPatient(patient: string, page: number): UseQueryResult<Page<Evenement>> {
  const gateway = useEvenementGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEvenement.patient(session.locataire(), patient, page), queryFn: () => gateway.listerEvenements(patient, page) });
}

export function useFormulairesSaisie(): UseQueryResult<readonly FormulaireSaisie[]> {
  const gateway = useEvenementGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEvenement.formulaires(session.locataire()), queryFn: () => gateway.listerFormulaires() });
}

export function useInstallationsEvenement(): UseQueryResult<readonly InstallationEvenement[]> {
  const gateway = useEvenementGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEvenement.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

export function useSaisirEvenement(patient: string): UseMutationResult<string, Error, NouvelEvenement> {
  const gateway = useEvenementGateway();
  const client = useQueryClient();
  const session = useSession();
  return useMutation({ mutationFn: (nouvel: NouvelEvenement) => gateway.saisir(patient, nouvel),
    onSuccess: () => client.invalidateQueries({ queryKey: clesEvenement.tout(session.locataire()) }) });
}
