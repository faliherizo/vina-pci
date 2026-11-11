import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { NouveauRole, NouvelleAttribution, NouvelUtilisateur } from "../../domaine/modele/Acces";
import { clesIdentite } from "../cle/clesIdentite";
import { useAccesGateway } from "./useAccesGateway";

/** Toute commande d'accès invalide les accès du tenant (rôles, utilisateurs, attributions). */
function useInvalidation(): () => Promise<void> {
  const session = useSession();
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesIdentite.tout(session.locataire()) });
}

export function useCreerRole(): UseMutationResult<string, Error, NouveauRole> {
  const gateway = useAccesGateway();
  return useMutation({ mutationFn: (nouveau: NouveauRole) => gateway.creerRole(nouveau), onSuccess: useInvalidation() });
}

export function useInscrireUtilisateur(): UseMutationResult<string, Error, NouvelUtilisateur> {
  const gateway = useAccesGateway();
  return useMutation({ mutationFn: (nouvel: NouvelUtilisateur) => gateway.inscrireUtilisateur(nouvel), onSuccess: useInvalidation() });
}

export function useChangerEtat(): UseMutationResult<void, Error, { readonly utilisateur: string; readonly actif: boolean }> {
  const gateway = useAccesGateway();
  return useMutation({ mutationFn: ({ utilisateur, actif }) => gateway.changerEtat(utilisateur, actif), onSuccess: useInvalidation() });
}

export function useAttribuer(utilisateur: string): UseMutationResult<string, Error, NouvelleAttribution> {
  const gateway = useAccesGateway();
  return useMutation({ mutationFn: (nouvelle: NouvelleAttribution) => gateway.attribuer(utilisateur, nouvelle),
    onSuccess: useInvalidation() });
}

export function useRetirerAttribution(utilisateur: string): UseMutationResult<void, Error, string> {
  const gateway = useAccesGateway();
  return useMutation({ mutationFn: (attribution: string) => gateway.retirerAttribution(utilisateur, attribution),
    onSuccess: useInvalidation() });
}
