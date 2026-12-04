import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type {
  ComparaisonCourbes, Courbe, DemandeComparaisonCourbes, DemandeCourbe, DemandeExportCas, DemandeResultat, DemandeVentilation, Exercice, Indicateur, InstallationAnalytique,
  NouvelIndicateur, ParametresAnalytique, PeriodeFinanciere, ResultatIndicateur, ResultatVentile, SaisieExercice, SaisieFormule,
  VentilationParPeriode,
} from "../../domaine/modele/Analytique";

/** Indicateurs, résultats, courbe et exports du tenant (ST-08, UI-11, UI-12). */
export interface AnalytiqueGateway {
  listerIndicateurs(): Promise<readonly Indicateur[]>;
  creer(nouvel: NouvelIndicateur): Promise<string>;
  reviser(indicateur: string, formule: SaisieFormule): Promise<void>;
  calculer(demande: DemandeResultat): Promise<ResultatIndicateur>;
  exporterResultat(demande: DemandeResultat, format: string): Promise<FichierTelecharge>;
  calculerCourbe(demande: DemandeCourbe): Promise<Courbe>;
  /** Courbe et année précédente, ou une courbe par installation de la portée (ST-35). */
  comparerCourbes(demande: DemandeComparaisonCourbes): Promise<ComparaisonCourbes>;
  exporterCas(demande: DemandeExportCas): Promise<FichierTelecharge>;
  lireParametres(): Promise<ParametresAnalytique>;
  listerInstallations(): Promise<readonly InstallationAnalytique[]>;
  /** Taux ventilé par spécialité, médecin ou période financière (ST-16 b). */
  ventiler(demande: DemandeVentilation): Promise<ResultatVentile>;
  /** Taux ventilé par l'axe, croisé avec les périodes de l'exercice demandé (ST-27). */
  ventilerParPeriode(demande: DemandeVentilation): Promise<VentilationParPeriode>;
  listerExercices(): Promise<readonly Exercice[]>;
  /** Création, ou remplacement des périodes de l'exercice du même nom ; rend son identifiant. */
  definirExercice(saisie: SaisieExercice): Promise<string>;
  /** Proposition de périodes, non enregistrée. */
  genererPeriodes(strategie: string, debut: string): Promise<readonly PeriodeFinanciere[]>;
  /** Âges de début des tranches du tenant (ST-36 b), croissants ; vide si aucune tranche n'est définie. */
  lireTranchesAge(): Promise<readonly number[]>;
  definirTranchesAge(bornes: readonly number[]): Promise<void>;
}
