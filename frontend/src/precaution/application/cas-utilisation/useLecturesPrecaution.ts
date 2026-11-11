import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { InstallationGeree, PagePrecautions, ParametresPrecaution } from "../../domaine/modele/Precaution";
import { clesPrecaution } from "../cle/clesPrecaution";
import { usePrecautionGateway } from "./usePrecautionGateway";

export function usePrecautions(patient: string, page: number): UseQueryResult<PagePrecautions> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesPrecaution.page(session.locataire(), patient, page), queryFn: () => gateway.lister(patient, page) });
}

export function useParametresPrecaution(): UseQueryResult<ParametresPrecaution> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesPrecaution.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function useInstallationsGerees(): UseQueryResult<readonly InstallationGeree[]> {
  const gateway = usePrecautionGateway();
  const session = useSession();
  return useQuery({ queryKey: clesPrecaution.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}
