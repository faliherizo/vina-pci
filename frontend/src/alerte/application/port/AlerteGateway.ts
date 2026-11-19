import type {
  Alerte, Contact, DesignationAlerte, InstallationAlerte, LeveePortage, NouveauPortage, Page, ParametresAlerte, Portage,
  RechercheContacts, SuiviContacts,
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
  /** Contacts d'un patient index (ST-17), unités libellées. */
  rechercherContacts(patient: string, recherche: RechercheContacts): Promise<readonly Contact[]>;
  /** Rend le nombre de suivis créés (un contact déjà suivi pour l'agent n'est pas dupliqué). */
  mettreSousSuivi(suivi: SuiviContacts): Promise<number>;
}
