import { useMutation, useQuery, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { ProfilConnexion } from "../../domaine/modele/Connexion";
import { clesIdentite } from "../cle/clesIdentite";
import { useConnexionGateway } from "./useConnexionGateway";

export function useProfilsConnexion(): UseQueryResult<readonly ProfilConnexion[]> {
  const gateway = useConnexionGateway();
  return useQuery({ queryKey: clesIdentite.profilsConnexion(), queryFn: () => gateway.profils() });
}

/** Ouvre la session du profil choisi ; les données en cache d'une session précédente sont oubliées. */
export function useOuvrirSession(): UseMutationResult<void, Error, string> {
  const gateway = useConnexionGateway();
  const session = useSession();
  const requetes = useQueryClient();
  return useMutation({
    mutationFn: async (profil: string) => {
      const jeton = await gateway.ouvrir(profil);
      requetes.removeQueries();
      session.ouvrir(jeton);
    },
  });
}
