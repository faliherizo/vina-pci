import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type {
  DemandeDenominateurs, Denominateurs, Exposition, InstallationExposition, Page, ParametresExposition,
} from "../../domaine/modele/Exposition";
import { clesExposition } from "../cle/clesExposition";
import { useExpositionGateway } from "./useExpositionGateway";

export function useExpositions(patient: string, page: number): UseQueryResult<Page<Exposition>> {
  const gateway = useExpositionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesExposition.patient(session.locataire(), patient, page), queryFn: () => gateway.listerExpositions(patient, page) });
}

const DEMANDE_VIDE: DemandeDenominateurs = { installationId: "", debut: "", fin: "" };

/** Dénominateurs de la demande soumise ; aucune requête tant qu'aucune demande n'est soumise. */
export function useDenominateurs(demande: DemandeDenominateurs | null): UseQueryResult<Denominateurs> {
  const gateway = useExpositionGateway();
  const session = useSession();
  const cible = demande ?? DEMANDE_VIDE;
  return useQuery({ queryKey: clesExposition.denominateurs(session.locataire(), cible.installationId, cible.debut, cible.fin),
    queryFn: () => gateway.calculerDenominateurs(cible), enabled: demande !== null });
}

export function useParametresExposition(): UseQueryResult<ParametresExposition> {
  const gateway = useExpositionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesExposition.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function useInstallationsExposition(): UseQueryResult<readonly InstallationExposition[]> {
  const gateway = useExpositionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesExposition.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}
