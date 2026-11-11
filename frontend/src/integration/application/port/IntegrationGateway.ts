import type { Connecteur, InstallationEmettrice, NouveauConnecteur, PageExceptions } from "../../domaine/modele/Integration";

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
}
