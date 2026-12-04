import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type {
  ComplementDeces, CriteresRapportMortalite, Deces, InstallationMortalite, NouveauDeces, RapportMortalite, ValeurLibellee,
} from "../../domaine/modele/Mortalite";
import { clesMortalite } from "../cle/clesMortalite";
import { useMortaliteGateway } from "./useMortaliteGateway";

export function useDeces(patient: string): UseQueryResult<Deces | null> {
  const gateway = useMortaliteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesMortalite.deces(session.locataire(), patient), queryFn: () => gateway.lireDeces(patient) });
}

/** Rapport des critères soumis ; aucune requête tant qu'aucun critère n'est soumis. */
export function useRapportMortalite(criteres: CriteresRapportMortalite | null): UseQueryResult<RapportMortalite> {
  const gateway = useMortaliteGateway();
  const session = useSession();
  const cible = criteres ?? { debut: "", fin: "", installationId: "", page: 1 };
  return useQuery({ queryKey: clesMortalite.rapport(session.locataire(), cible), queryFn: () => gateway.rapporter(cible),
    enabled: criteres !== null });
}

export function useInstallationsMortalite(): UseQueryResult<readonly InstallationMortalite[]> {
  const gateway = useMortaliteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesMortalite.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

/** Libellés des agents ; un refus (permission absente) laisse l'identifiant affiché, sans bloquer le rapport. */
export function useAgentsMortalite(): UseQueryResult<readonly ValeurLibellee[]> {
  const gateway = useMortaliteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesMortalite.agents(session.locataire()), queryFn: () => gateway.listerAgents() });
}

/** Libellés des programmes ; même repli que pour les agents. */
export function useProgrammesMortalite(): UseQueryResult<readonly ValeurLibellee[]> {
  const gateway = useMortaliteGateway();
  const session = useSession();
  return useQuery({ queryKey: clesMortalite.programmes(session.locataire()), queryFn: () => gateway.listerProgrammes() });
}

/** Toute écriture invalide les lectures du module pour ce tenant (fiche et rapport). */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const session = useSession();
  return () => client.invalidateQueries({ queryKey: clesMortalite.tout(session.locataire()) });
}

export function useDeclarerDeces(patient: string): UseMutationResult<string, Error, NouveauDeces> {
  const gateway = useMortaliteGateway();
  return useMutation({ mutationFn: (nouveau: NouveauDeces) => gateway.declarer(patient, nouveau), onSuccess: useInvalidation() });
}

export function useRetirerDeces(patient: string, deces: string): UseMutationResult<void, Error, void> {
  const gateway = useMortaliteGateway();
  return useMutation({ mutationFn: () => gateway.retirer(patient, deces), onSuccess: useInvalidation() });
}

export function useCompleterDeces(patient: string, deces: string): UseMutationResult<void, Error, ComplementDeces> {
  const gateway = useMortaliteGateway();
  return useMutation({ mutationFn: (complement: ComplementDeces) => gateway.completer(patient, deces, complement), onSuccess: useInvalidation() });
}
