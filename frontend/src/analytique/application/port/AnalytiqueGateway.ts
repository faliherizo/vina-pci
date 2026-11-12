import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type {
  Courbe, DemandeCourbe, DemandeExportCas, DemandeResultat, Indicateur, InstallationAnalytique, NouvelIndicateur, ParametresAnalytique,
  ResultatIndicateur, SaisieFormule,
} from "../../domaine/modele/Analytique";

/** Indicateurs, résultats, courbe et exports du tenant (ST-08, UI-11, UI-12). */
export interface AnalytiqueGateway {
  listerIndicateurs(): Promise<readonly Indicateur[]>;
  creer(nouvel: NouvelIndicateur): Promise<string>;
  reviser(indicateur: string, formule: SaisieFormule): Promise<void>;
  calculer(demande: DemandeResultat): Promise<ResultatIndicateur>;
  exporterResultat(demande: DemandeResultat, format: string): Promise<FichierTelecharge>;
  calculerCourbe(demande: DemandeCourbe): Promise<Courbe>;
  exporterCas(demande: DemandeExportCas): Promise<FichierTelecharge>;
  lireParametres(): Promise<ParametresAnalytique>;
  listerInstallations(): Promise<readonly InstallationAnalytique[]>;
}
