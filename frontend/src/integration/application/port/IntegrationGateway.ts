import type { FichierTelecharge } from "../../../commun/domaine/modele/FichierTelecharge";
import type {
  Connecteur, DemandeReprise, DescriptionCsv, Ecouteur, InstallationEmettrice, LotMigration, NouveauConnecteur, PageExceptions, PageLots,
  NatureReprise, PageRejets, PageReprises, Reprise,
} from "../../domaine/modele/Integration";

/** Connecteurs du tenant et file des messages en exception (ST-01, UI-29 et UI-23). */
export interface IntegrationGateway {
  listerConnecteurs(): Promise<readonly Connecteur[]>;
  creerConnecteur(nouveau: NouveauConnecteur): Promise<string>;
  changerEtat(connecteur: string, actif: boolean): Promise<void>;
  listerExceptions(page: number): Promise<PageExceptions>;
  /** Installations du tenant proposées comme émettrices. */
  listerInstallations(): Promise<readonly InstallationEmettrice[]>;
  /** Codes des types d'identifiant actifs du tenant (ST-13). */
  listerTypesIdentifiant(): Promise<readonly string[]>;
  /** Rejoue un lot de messages HL7 par ce connecteur et rend son rapport de réconciliation (ST-10). */
  /** Lot HL7 (ST-10) ou, description fournie, CSV d'admissions (ST-29). */
  chargerLot(connecteur: string, contenu: string, csv: DescriptionCsv | null): Promise<LotMigration>;
  listerLots(page: number): Promise<PageLots>;
  /** Écouteurs MLLP des connecteurs du tenant (ST-15), en nombre borné par l'installation. */
  listerEcouteurs(): Promise<readonly Ecouteur[]>;
  /** Gabarit CSV de reprise de cette nature, publié avec la solution (ST-47, ST-48, CA-1). */
  telechargerGabaritReprise(nature: NatureReprise): Promise<FichierTelecharge>;
  /** Reprend les données de cette nature du système maison et rend le rapport (ST-47, ST-48). */
  reprendre(nature: NatureReprise, demande: DemandeReprise): Promise<Reprise>;
  listerReprises(page: number): Promise<PageReprises>;
  /** Lignes rejetées d'une reprise, par numéro. */
  listerRejetsReprise(reprise: string, page: number): Promise<PageRejets>;
}
