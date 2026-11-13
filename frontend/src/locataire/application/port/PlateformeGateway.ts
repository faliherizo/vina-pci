import type { Destruction, Locataire, NouveauLocataire, PageLocataires } from "../../domaine/modele/Locataire";

/** Console de la plateforme (MT-01, MT-09 b) : registre des tenants, statut, destruction attestée. */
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
}
