import type { Installation, NouvelleInstallation, NouvelleStructure, TypeInstallation, Unite } from "../../domaine/modele/Installation";

/** Structure du tenant : installations (référentiel borné) et unités par installation. */
export interface OrganisationGateway {
  listerInstallations(): Promise<readonly Installation[]>;
  /** Types d'installation du catalogue du tenant, retirés compris (une installation peut en porter un). */
  listerTypes(): Promise<readonly TypeInstallation[]>;
  creerInstallation(nouvelle: NouvelleInstallation): Promise<string>;
  fermerInstallation(installation: string, date: string): Promise<void>;
  listerUnites(installation: string): Promise<readonly Unite[]>;
  creerUnite(installation: string, nouvelle: NouvelleStructure): Promise<string>;
}
