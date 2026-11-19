import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { DesignationAlerte, LeveePortage, NouveauPortage, SuiviContacts } from "../../domaine/modele/Alerte";
import { clesAlerte } from "../cle/clesAlerte";
import { useAlerteGateway } from "./useAlerteGateway";

function useInvalidation(cle: readonly unknown[]): () => Promise<void> {
  const client = useQueryClient();
  return () => client.invalidateQueries({ queryKey: cle });
}

export function useAccuser(): UseMutationResult<void, Error, string> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useMutation({ mutationFn: (alerte: string) => gateway.accuser(alerte),
    onSuccess: useInvalidation(clesAlerte.alertes(session.locataire())) });
}

export function useDeclarerPortage(patient: string): UseMutationResult<string, Error, NouveauPortage> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useMutation({ mutationFn: (nouveau: NouveauPortage) => gateway.declarerPortage(patient, nouveau),
    onSuccess: useInvalidation(clesAlerte.portages(session.locataire(), patient)) });
}

export function useLeverPortage(patient: string, portage: string): UseMutationResult<void, Error, LeveePortage> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useMutation({ mutationFn: (levee: LeveePortage) => gateway.leverPortage(patient, portage, levee),
    onSuccess: useInvalidation(clesAlerte.portages(session.locataire(), patient)) });
}

export function useDesignerAlerte(): UseMutationResult<void, Error, DesignationAlerte> {
  const gateway = useAlerteGateway();
  const session = useSession();
  return useMutation({ mutationFn: (designation: DesignationAlerte) => gateway.designer(designation),
    onSuccess: useInvalidation(clesAlerte.parametres(session.locataire())) });
}

/** Met des contacts sous suivi ; les recherches de contacts et les portages sont relus. */
export function useMettreSousSuivi(): UseMutationResult<number, Error, SuiviContacts> {
  const gateway = useAlerteGateway();
  const session = useSession();
  const client = useQueryClient();
  return useMutation({ mutationFn: (suivi: SuiviContacts) => gateway.mettreSousSuivi(suivi),
    onSuccess: () => Promise.all([client.invalidateQueries({ queryKey: clesAlerte.contacts(session.locataire()) }),
      client.invalidateQueries({ queryKey: ["alerte", session.locataire(), "portages"] })]).then(() => undefined) });
}
