import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { DesignationEclosion, NouvelleEclosion, Perimetre, Rattachement, RegleSignal } from "../../domaine/modele/Eclosion";
import { clesEclosion } from "../cle/clesEclosion";
import { useEclosionGateway } from "./useEclosionGateway";

/** Toute écriture invalide les lectures du module pour ce tenant (registre, fiche, signaux, paramètres). */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const session = useSession();
  return () => client.invalidateQueries({ queryKey: clesEclosion.tout(session.locataire()) });
}

export function useOuvrirEclosion(): UseMutationResult<string, Error, NouvelleEclosion> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (nouvelle: NouvelleEclosion) => gateway.ouvrir(nouvelle), onSuccess: useInvalidation() });
}

export function useAjusterEclosion(id: string): UseMutationResult<void, Error, Perimetre> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (perimetre: Perimetre) => gateway.ajuster(id, perimetre), onSuccess: useInvalidation() });
}

export function useRattacherCas(id: string): UseMutationResult<void, Error, Rattachement> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (rattachement: Rattachement) => gateway.rattacher(id, rattachement), onSuccess: useInvalidation() });
}

export function useCloturerEclosion(id: string): UseMutationResult<void, Error, string> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (fin: string) => gateway.cloturer(id, fin), onSuccess: useInvalidation() });
}

export function useDesignerEclosion(): UseMutationResult<void, Error, DesignationEclosion> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (designation: DesignationEclosion) => gateway.designer(designation), onSuccess: useInvalidation() });
}

export function useDefinirRegles(): UseMutationResult<void, Error, readonly RegleSignal[]> {
  const gateway = useEclosionGateway();
  return useMutation({ mutationFn: (regles: readonly RegleSignal[]) => gateway.definirRegles(regles), onSuccess: useInvalidation() });
}
