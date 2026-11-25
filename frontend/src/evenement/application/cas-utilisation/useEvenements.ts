import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { CriteresRapport, Evenement, FormulaireAlerte, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page, RapportEvenements } from "../../domaine/modele/Evenement";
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

/** ST-23 : formulaires d'alerte de complication. */
export function useAlertesComplication(): UseQueryResult<readonly FormulaireAlerte[]> {
  const gateway = useEvenementGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEvenement.alertes(session.locataire()), queryFn: () => gateway.lireAlertes() });
}

export function useDesignerAlertes(): UseMutationResult<void, Error, readonly string[]> {
  const gateway = useEvenementGateway();
  const client = useQueryClient();
  const session = useSession();
  return useMutation({ mutationFn: (formulaires: readonly string[]) => gateway.designerAlertes(formulaires),
    onSuccess: () => client.invalidateQueries({ queryKey: clesEvenement.alertes(session.locataire()) }) });
}

/** ST-19 : rapport des événements ; aucune requête tant que formulaire, champ et installation ne sont pas choisis. */
export function useRapportEvenements(criteres: CriteresRapport): UseQueryResult<RapportEvenements> {
  const gateway = useEvenementGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEvenement.rapport(session.locataire(), criteres), queryFn: () => gateway.rapporter(criteres),
    enabled: criteres.formulaireId !== "" && criteres.champ !== "" && criteres.installationId !== "" });
}
