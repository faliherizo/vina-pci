import type { Destinataires, PageNotifications } from "../../domaine/modele/Notification";

/** Destinataires des notifications du tenant, boîte d'envoi (MT-08 a) et canal courriel (ST-32). */
export interface NotificationGateway {
  lireDestinataires(): Promise<Destinataires>;
  definirDestinataires(destinataires: Readonly<Record<string, readonly string[]>>): Promise<void>;
  listerNotifications(page: number): Promise<PageNotifications>;
  /** Canal courriel du tenant (ST-32) : actif par défaut. */
  lireCourrielActif(): Promise<boolean>;
  definirCourrielActif(actif: boolean): Promise<void>;
}
