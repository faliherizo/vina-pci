import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import type { ContenuOffre, NouveauLocataire, NouvelleOffre } from "../../domaine/modele/Locataire";
import { clesPlateforme } from "../cle/clesPlateforme";
import { usePlateformeGateway } from "./usePlateformeGateway";

/** Toute commande de la console relit le registre, la fiche et la destruction. */
function useRelecture(): () => Promise<void> {
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesPlateforme.tout() });
}

export function useInscrireLocataire(): UseMutationResult<string, Error, NouveauLocataire> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (nouveau: NouveauLocataire) => gateway.inscrire(nouveau), onSuccess: relire });
}

export function useSuspendreLocataire(id: string): UseMutationResult<void, Error, string> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (motif: string) => gateway.suspendre(id, motif), onSuccess: relire });
}

export function useReactiverLocataire(id: string): UseMutationResult<void, Error, void> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: () => gateway.reactiver(id), onSuccess: relire });
}

export function useDemanderDestruction(id: string): UseMutationResult<void, Error, { readonly motif: string; readonly code: string }> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: ({ motif, code }: { readonly motif: string; readonly code: string }) =>
    gateway.demanderDestruction(id, motif, code), onSuccess: relire });
}

export function useApprouverDestruction(id: string): UseMutationResult<void, Error, void> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: () => gateway.approuverDestruction(id), onSuccess: relire });
}

export function useDefinirModules(id: string): UseMutationResult<void, Error, readonly string[]> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (inactifs: readonly string[]) => gateway.definirModules(id, inactifs), onSuccess: relire });
}

export function useCreerOffre(): UseMutationResult<string, Error, NouvelleOffre> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (nouvelle: NouvelleOffre) => gateway.creerOffre(nouvelle), onSuccess: relire });
}

export function useModifierOffre(id: string): UseMutationResult<void, Error, ContenuOffre> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (contenu: ContenuOffre) => gateway.modifierOffre(id, contenu), onSuccess: relire });
}

export function useAttribuerOffre(id: string): UseMutationResult<void, Error, string | null> {
  const gateway = usePlateformeGateway();
  const relire = useRelecture();
  return useMutation({ mutationFn: (offre: string | null) => gateway.attribuerOffre(id, offre), onSuccess: relire });
}
