import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { createContext, useContext } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { CompteOdbcEmis, CompteOdbcRattache, ComptesOdbc } from "../../domaine/modele/CompteOdbc";
import { clesExtraction } from "../cle/clesExtraction";
import type { ComptesOdbcGateway } from "../port/ComptesOdbcGateway";

export const ContexteComptesOdbc = createContext<ComptesOdbcGateway | null>(null);

export function useComptesOdbcGateway(): ComptesOdbcGateway {
  const gateway = useContext(ContexteComptesOdbc);
  if (gateway === null) throw new Error("ContexteComptesOdbc absent : composer l'application avec ses fournisseurs.");
  return gateway;
}

export function useComptesOdbc(): UseQueryResult<ComptesOdbc> {
  const gateway = useComptesOdbcGateway();
  const locataire = useSession().locataire();
  return useQuery({ queryKey: clesExtraction.comptesOdbc(locataire), queryFn: () => gateway.lister() });
}

function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const locataire = useSession().locataire();
  return () => client.invalidateQueries({ queryKey: clesExtraction.comptesOdbc(locataire) });
}

// gcTime 0 : le mot de passe remis une seule fois ne séjourne pas dans le cache des mutations une fois la modale fermée.
export function useCreerCompteOdbc(): UseMutationResult<CompteOdbcEmis, Error, string> {
  const gateway = useComptesOdbcGateway();
  return useMutation({ mutationFn: (libelle: string) => gateway.creer(libelle), onSuccess: useInvalidation(), gcTime: 0 });
}

/** Identité et libellé de l'identité Entra ID à rattacher (ST-77). */
export interface Rattachement {
  readonly identite: string;
  readonly libelle: string;
}

export function useRattacherIdentiteEntra(): UseMutationResult<CompteOdbcRattache, Error, Rattachement> {
  const gateway = useComptesOdbcGateway();
  return useMutation({ mutationFn: ({ identite, libelle }: Rattachement) => gateway.rattacher(identite, libelle), onSuccess: useInvalidation() });
}

export function useRenouvelerCompteOdbc(nom: string): UseMutationResult<CompteOdbcEmis, Error, void> {
  const gateway = useComptesOdbcGateway();
  return useMutation({ mutationFn: () => gateway.renouveler(nom), onSuccess: useInvalidation(), gcTime: 0 });
}

export function useRevoquerCompteOdbc(nom: string): UseMutationResult<void, Error, void> {
  const gateway = useComptesOdbcGateway();
  return useMutation({ mutationFn: () => gateway.revoquer(nom), onSuccess: useInvalidation() });
}
