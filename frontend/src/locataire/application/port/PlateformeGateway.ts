import type { Destruction, Locataire, ModuleLocataire, NouveauLocataire, PageLocataires } from "../../domaine/modele/Locataire";

/** Console de la plateforme (MT-01, MT-09 b, MT-10 a) : registre des tenants, statut, destruction attestée, modules. */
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
}
