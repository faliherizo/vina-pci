import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Definition, ParametresSurveillance } from "../../domaine/modele/Surveillance";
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
