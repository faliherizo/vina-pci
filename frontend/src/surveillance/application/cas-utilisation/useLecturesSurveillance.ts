import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { AcquisitionCas, Definition, JeuReference, DetailCas, InstallationCas, PageCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { clesSurveillance } from "../cle/clesSurveillance";
import { useSurveillanceGateway } from "./useSurveillanceGateway";

export function useDefinitions(): UseQueryResult<readonly Definition[]> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.definitions(session.locataire()), queryFn: () => gateway.listerDefinitions() });
}

export function useParametresSurveillance(): UseQueryResult<ParametresSurveillance> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function usePageCas(page: number, patient: string | null, acquisition: AcquisitionCas | null = null): UseQueryResult<PageCas> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.page(session.locataire(), page, patient, acquisition),
    queryFn: () => gateway.listerCas(page, patient, acquisition) });
}

export function useSeuilNosocomial(): UseQueryResult<number | null> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.seuil(session.locataire()), queryFn: () => gateway.lireSeuilNosocomial() });
}

export function useDetailCas(id: string): UseQueryResult<DetailCas> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.detail(session.locataire(), id), queryFn: () => gateway.lireCas(id) });
}

export function useInstallationsCas(): UseQueryResult<readonly InstallationCas[]> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

export function useJeuReference(): UseQueryResult<JeuReference | null> {
  const gateway = useSurveillanceGateway();
  const session = useSession();
  return useQuery({ queryKey: clesSurveillance.jeuReference(session.locataire()), queryFn: () => gateway.lireJeuReference() });
}
