import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type { DemandeReprise, DescriptionCsv, LotMigration, NouveauConnecteur, Reprise } from "../../domaine/modele/Integration";
import { clesIntegration } from "../cle/clesIntegration";
import { useIntegrationGateway } from "./useIntegrationGateway";

function useInvalidation(): () => Promise<void> {
  const session = useSession();
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: clesIntegration.connecteurs(session.locataire()) });
}

export function useCreerConnecteur(): UseMutationResult<string, Error, NouveauConnecteur> {
  const gateway = useIntegrationGateway();
  return useMutation({ mutationFn: (nouveau: NouveauConnecteur) => gateway.creerConnecteur(nouveau), onSuccess: useInvalidation() });
}

export function useChangerEtatConnecteur(): UseMutationResult<void, Error, { readonly connecteur: string; readonly actif: boolean }> {
  const gateway = useIntegrationGateway();
  return useMutation({ mutationFn: ({ connecteur, actif }) => gateway.changerEtat(connecteur, actif), onSuccess: useInvalidation() });
}

/** Lot à charger : connecteur, contenu lu dans le navigateur et, pour un CSV, sa description (ST-29). */
export interface LotACharger {
  readonly connecteur: string;
  readonly contenu: string;
  readonly csv: DescriptionCsv | null;
}

/** Rejoue un lot de migration (ST-10, ST-29) puis relit l'historique des rapports et la file des exceptions. */
export function useChargerLot(): UseMutationResult<LotMigration, Error, LotACharger> {
  const gateway = useIntegrationGateway();
  const session = useSession();
  const client = useQueryClient();
  return useMutation({ mutationFn: ({ connecteur, contenu, csv }) => gateway.chargerLot(connecteur, contenu, csv),
    onSuccess: () => client.invalidateQueries({ queryKey: ["integration", session.locataire()] }) });
}

/** Reprend les portages du système maison (ST-47) puis relit l'historique des reprises. */
export function useReprendrePortages(): UseMutationResult<Reprise, Error, DemandeReprise> {
  const gateway = useIntegrationGateway();
  const session = useSession();
  const client = useQueryClient();
  return useMutation({ mutationFn: (demande: DemandeReprise) => gateway.reprendrePortages(demande),
    onSuccess: () => client.invalidateQueries({ queryKey: ["integration", session.locataire(), "reprises"] }) });
}

/** Télécharge le gabarit de reprise des portages (ST-47, CA-1). */
export function useTelechargerGabaritReprise(): UseMutationResult<FichierTelecharge, Error, undefined> {
  const gateway = useIntegrationGateway();
  return useMutation({ mutationFn: () => gateway.telechargerGabaritReprise() });
}
