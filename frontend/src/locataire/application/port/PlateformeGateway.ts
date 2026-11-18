import type { Abonnement, ContenuOffre, Destruction, Locataire, ModuleLocataire, ModulePlateforme, NouveauLocataire, NouvelleOffre, Offre,
  PageLocataires } from "../../domaine/modele/Locataire";

/** Console de la plateforme (MT-01, MT-09 b, MT-10 a, MT-10 b) : registre des tenants, statut, destruction attestée, modules, offres. */
export interface PlateformeGateway {
  lister(page: number): Promise<PageLocataires>;
  lire(id: string): Promise<Locataire>;
  inscrire(nouveau: NouveauLocataire): Promise<string>;
  suspendre(id: string, motif: string): Promise<void>;
  reactiver(id: string): Promise<void>;
  /** Aucune demande : `null`. */
  destruction(id: string): Promise<Destruction | null>;
  demanderDestruction(id: string, motif: string, codeConfirmation: string): Promise<void>;
  approuverDestruction(id: string): Promise<void>;
  /** Modules du tenant et leur état (MT-10 a). */
  modules(id: string): Promise<readonly ModuleLocataire[]>;
  /** Désactive ces modules ; tous les autres deviennent actifs. */
  definirModules(id: string, inactifs: readonly string[]): Promise<void>;
  /** Modules de la plateforme, pour composer une offre (MT-10 b). */
  modulesPlateforme(): Promise<readonly ModulePlateforme[]>;
  /** Catalogue des offres, trié par code. */
  offres(): Promise<readonly Offre[]>;
  creerOffre(nouvelle: NouvelleOffre): Promise<string>;
  modifierOffre(id: string, contenu: ContenuOffre): Promise<void>;
  /** Offre souscrite et licences actives du tenant. */
  abonnement(id: string): Promise<Abonnement>;
  /** Offre `null` : refusée par le serveur sur le champ « offre ». */
  attribuerOffre(id: string, offre: string | null): Promise<void>;
}
