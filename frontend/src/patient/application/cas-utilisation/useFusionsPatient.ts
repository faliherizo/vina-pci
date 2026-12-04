import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { FusionDossiers } from "../../domaine/modele/Patient";
import { clesPatient } from "../cle/clesPatient";
import { usePatientGateway } from "./usePatientGateway";

/** Fusions de dossiers du patient (ST-38), lues depuis sa fiche. */
export function useFusionsPatient(id: string): UseQueryResult<readonly FusionDossiers[]> {
  const gateway = usePatientGateway();
  const session = useSession();
  return useQuery({ queryKey: clesPatient.fusions(session.locataire(), id), queryFn: () => gateway.fusions(id) });
}
