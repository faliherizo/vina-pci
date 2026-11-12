import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type { DemandeExportCas, DemandeResultat, NouvelIndicateur, SaisieFormule } from "../../domaine/modele/Analytique";
import { clesAnalytique } from "../cle/clesAnalytique";
import { useAnalytiqueGateway } from "./useAnalytiqueGateway";

/** Toute écriture invalide les lectures du module pour ce tenant. */
function useInvalidation(): () => Promise<void> {
  const client = useQueryClient();
  const session = useSession();
  return () => client.invalidateQueries({ queryKey: clesAnalytique.tout(session.locataire()) });
}

export function useCreerIndicateur(): UseMutationResult<string, Error, NouvelIndicateur> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: (nouvel: NouvelIndicateur) => gateway.creer(nouvel), onSuccess: useInvalidation() });
}

export function useReviserIndicateur(indicateur: string): UseMutationResult<void, Error, SaisieFormule> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: (formule: SaisieFormule) => gateway.reviser(indicateur, formule), onSuccess: useInvalidation() });
}

export interface ExportResultat {
  readonly demande: DemandeResultat;
  readonly format: string;
}

export function useExporterResultat(): UseMutationResult<FichierTelecharge, Error, ExportResultat> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: ({ demande, format }: ExportResultat) => gateway.exporterResultat(demande, format) });
}

export function useExporterCas(): UseMutationResult<FichierTelecharge, Error, DemandeExportCas> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: (demande: DemandeExportCas) => gateway.exporterCas(demande) });
}
