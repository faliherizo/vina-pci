import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { Sejour } from "../../domaine/modele/Parcours";
import { clesParcours } from "../cle/clesParcours";
import { useParcoursGateway } from "./useParcoursGateway";

export function useSejours(patient: string): UseQueryResult<readonly Sejour[]> {
  const gateway = useParcoursGateway();
  const session = useSession();
  return useQuery({ queryKey: clesParcours.sejours(session.locataire(), patient), queryFn: () => gateway.listerSejours(patient) });
}
