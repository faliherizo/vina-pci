import type {
  Attribution, InstallationPortee, NouveauRole, NouvelleAttribution, NouvelUtilisateur, PageUtilisateurs, Role,
} from "../../domaine/modele/Acces";

/** Administration des accès du tenant (MT-07) : rôles, utilisateurs, attributions. */
export interface AccesGateway {
  listerPermissions(): Promise<readonly string[]>;
  listerRoles(): Promise<readonly Role[]>;
  creerRole(nouveau: NouveauRole): Promise<string>;
  listerUtilisateurs(page: number): Promise<PageUtilisateurs>;
  inscrireUtilisateur(nouvel: NouvelUtilisateur): Promise<string>;
  changerEtat(utilisateur: string, actif: boolean): Promise<void>;
  listerAttributions(utilisateur: string): Promise<readonly Attribution[]>;
  attribuer(utilisateur: string, nouvelle: NouvelleAttribution): Promise<string>;
  retirerAttribution(utilisateur: string, attribution: string): Promise<void>;
  /** Installations du tenant proposées comme portée. */
  listerInstallations(): Promise<readonly InstallationPortee[]>;
}
