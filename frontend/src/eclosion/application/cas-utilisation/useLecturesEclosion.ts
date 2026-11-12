import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type {
  CasCandidat, DetailEclosion, Eclosion, InstallationEclosion, Page, ParametresEclosion, Signal,
} from "../../domaine/modele/Eclosion";
import { clesEclosion } from "../cle/clesEclosion";
import { useEclosionGateway } from "./useEclosionGateway";

export function useEclosions(page: number, ouvertes: boolean): UseQueryResult<Page<Eclosion>> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.registre(session.locataire(), page, ouvertes),
    queryFn: () => gateway.listerEclosions(page, ouvertes) });
}

export function useEclosion(id: string): UseQueryResult<DetailEclosion> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.fiche(session.locataire(), id), queryFn: () => gateway.lireEclosion(id) });
}

export function useSignaux(): UseQueryResult<readonly Signal[]> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.signaux(session.locataire()), queryFn: () => gateway.listerSignaux() });
}

export function useParametresEclosion(): UseQueryResult<ParametresEclosion> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function useInstallationsEclosion(): UseQueryResult<readonly InstallationEclosion[]> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

export function useCasCandidats(page: number): UseQueryResult<Page<CasCandidat>> {
  const gateway = useEclosionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesEclosion.cas(session.locataire(), page), queryFn: () => gateway.listerCas(page) });
}
