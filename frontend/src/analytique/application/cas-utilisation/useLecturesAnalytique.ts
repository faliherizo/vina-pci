import { skipToken, useQuery, type UseQueryResult } from "@tanstack/react-query";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import type {
  Courbe, DemandeCourbe, DemandeResultat, DemandeVentilation, Exercice, Indicateur, InstallationAnalytique, ParametresAnalytique,
  ResultatIndicateur, ResultatVentile, VentilationParPeriode,
} from "../../domaine/modele/Analytique";
import { clesAnalytique } from "../cle/clesAnalytique";
import { useAnalytiqueGateway } from "./useAnalytiqueGateway";

const RESULTAT_VIDE: DemandeResultat = { indicateurId: "", installationId: "", debut: "", fin: "" };
const COURBE_VIDE: DemandeCourbe = { programmeId: "", installationId: "", debut: "", fin: "", granularite: "" };

export function useIndicateurs(): UseQueryResult<readonly Indicateur[]> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.indicateurs(session.locataire()), queryFn: () => gateway.listerIndicateurs() });
}

/** Résultat de la demande soumise ; aucune requête tant qu'aucune demande n'est soumise. */
export function useResultat(demande: DemandeResultat | null): UseQueryResult<ResultatIndicateur> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  const cible = demande ?? RESULTAT_VIDE;
  return useQuery({ queryKey: clesAnalytique.resultat(session.locataire(), cible), queryFn: () => gateway.calculer(cible),
    enabled: demande !== null });
}

/** Courbe de la demande soumise ; aucune requête tant qu'aucune demande n'est soumise. */
export function useCourbe(demande: DemandeCourbe | null): UseQueryResult<Courbe> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  const cible = demande ?? COURBE_VIDE;
  return useQuery({ queryKey: clesAnalytique.courbe(session.locataire(), cible), queryFn: () => gateway.calculerCourbe(cible),
    enabled: demande !== null });
}

export function useParametresAnalytique(): UseQueryResult<ParametresAnalytique> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.parametres(session.locataire()), queryFn: () => gateway.lireParametres() });
}

export function useInstallationsAnalytique(): UseQueryResult<readonly InstallationAnalytique[]> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.installations(session.locataire()), queryFn: () => gateway.listerInstallations() });
}

/** Taux ventilé d'une demande soumise (ST-16 b) : le composant qui l'affiche n'existe qu'une fois la demande soumise. */
export function useVentilation(demande: DemandeVentilation): UseQueryResult<ResultatVentile> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.ventilation(session.locataire(), demande), queryFn: () => gateway.ventiler(demande) });
}

/** Taux ventilé croisé avec les périodes (ST-27) ; aucune requête avant la soumission (demande nulle). */
export function useVentilationParPeriode(demande: DemandeVentilation | null): UseQueryResult<VentilationParPeriode> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.ventilationParPeriode(session.locataire(), demande),
    queryFn: demande === null ? skipToken : () => gateway.ventilerParPeriode(demande) });
}

/** Âges de début des tranches d'âge du tenant (ST-36 b). */
export function useTranchesAge(): UseQueryResult<readonly number[]> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.tranchesAge(session.locataire()), queryFn: () => gateway.lireTranchesAge() });
}

export function useExercices(): UseQueryResult<readonly Exercice[]> {
  const gateway = useAnalytiqueGateway();
  const session = useSession();
  return useQuery({ queryKey: clesAnalytique.exercices(session.locataire()), queryFn: () => gateway.listerExercices() });
}
