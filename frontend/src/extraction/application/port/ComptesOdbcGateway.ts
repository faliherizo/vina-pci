import type { CompteOdbcEmis, ComptesOdbc } from "../../domaine/modele/CompteOdbc";

/** Comptes ODBC du tenant (ST-74, ADR 0064), gérés par le pilote. */
export interface ComptesOdbcGateway {
  lister(): Promise<ComptesOdbc>;
  creer(libelle: string): Promise<CompteOdbcEmis>;
  renouveler(nom: string): Promise<CompteOdbcEmis>;
  revoquer(nom: string): Promise<void>;
}
