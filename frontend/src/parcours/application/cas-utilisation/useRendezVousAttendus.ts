import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { PageRendezVousAttendus } from "../../domaine/modele/Parcours";
import { clesParcours } from "../cle/clesParcours";
import { useParcoursGateway } from "./useParcoursGateway";

/** ST-51 : porteurs attendus en clinique, page demandée (paginés par le serveur). */
export function useRendezVousAttendus(page: number): UseQueryResult<PageRendezVousAttendus> {
  const gateway = useParcoursGateway();
  const session = useSession();
  return useQuery({ queryKey: clesParcours.rendezVousAttendus(session.locataire(), page), queryFn: () => gateway.listerRendezVousAttendus(page) });
}
