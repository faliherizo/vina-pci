import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type {
  DemandeExportCas, DemandeResultat, NouvelIndicateur, PeriodeFinanciere, SaisieExercice, SaisieFormule,
} from "../../domaine/modele/Analytique";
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

export function useDefinirExercice(): UseMutationResult<string, Error, SaisieExercice> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: (saisie: SaisieExercice) => gateway.definirExercice(saisie), onSuccess: useInvalidation() });
}

/** Remplace les tranches d'âge du tenant (ST-36 b) ; les taux ventilés par tranche sont relus. */
export function useDefinirTranchesAge(): UseMutationResult<void, Error, readonly number[]> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: (bornes: readonly number[]) => gateway.definirTranchesAge(bornes), onSuccess: useInvalidation() });
}

/** Méthode de découpage choisie (contrôlée par le serveur) et premier jour de l'exercice. */
export interface DemandeGeneration {
  readonly strategie: string;
  readonly debut: string;
}

/** Proposition de périodes (lecture sans effet, déclenchée par l'utilisatrice) : rien n'est enregistré. */
export function useGenererPeriodes(): UseMutationResult<readonly PeriodeFinanciere[], Error, DemandeGeneration> {
  const gateway = useAnalytiqueGateway();
  return useMutation({ mutationFn: ({ strategie, debut }: DemandeGeneration) => gateway.genererPeriodes(strategie, debut) });
}
