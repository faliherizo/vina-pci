import type {
  Alerte, DesignationAlerte, InstallationAlerte, LeveePortage, NouveauPortage, Page, ParametresAlerte, Portage,
} from "../../domaine/modele/Alerte";

/** File des alertes porteur, portages d'un patient et paramètres du tenant (ST-05, UI-39). */
export interface AlerteGateway {
  /** File (`enAttente`) ou historique complet, paginés. */
  listerAlertes(page: number, enAttente: boolean): Promise<Page<Alerte>>;
  accuser(alerte: string): Promise<void>;
  listerPortages(patient: string, page: number): Promise<Page<Portage>>;
  declarerPortage(patient: string, nouveau: NouveauPortage): Promise<string>;
  leverPortage(patient: string, portage: string, levee: LeveePortage): Promise<void>;
  lireParametres(): Promise<ParametresAlerte>;
  designer(designation: DesignationAlerte): Promise<void>;
  /** Installations actives du tenant, pour libeller la destination d'une alerte. */
  listerInstallations(): Promise<readonly InstallationAlerte[]>;
}
