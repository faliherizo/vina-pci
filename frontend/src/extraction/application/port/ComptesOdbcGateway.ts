import type { CompteOdbcEmis, CompteOdbcRattache, ComptesOdbc } from "../../domaine/modele/CompteOdbc";

/** Comptes ODBC du tenant (ST-74, ADR 0064), gérés par le pilote ; identités Entra ID rattachées (ST-77). */
export interface ComptesOdbcGateway {
  lister(): Promise<ComptesOdbc>;
  creer(libelle: string): Promise<CompteOdbcEmis>;
  rattacher(identite: string, libelle: string): Promise<CompteOdbcRattache>;
  renouveler(nom: string): Promise<CompteOdbcEmis>;
  revoquer(nom: string): Promise<void>;
}
