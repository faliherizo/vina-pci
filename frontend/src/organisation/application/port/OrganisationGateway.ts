import type { Installation, NouvelleInstallation, NouvelleStructure, Unite } from "../../domaine/modele/Installation";

/** Structure du tenant : installations (référentiel borné) et unités par installation. */
export interface OrganisationGateway {
  listerInstallations(): Promise<readonly Installation[]>;
  creerInstallation(nouvelle: NouvelleInstallation): Promise<string>;
  fermerInstallation(installation: string, date: string): Promise<void>;
  listerUnites(installation: string): Promise<readonly Unite[]>;
  creerUnite(installation: string, nouvelle: NouvelleStructure): Promise<string>;
}
