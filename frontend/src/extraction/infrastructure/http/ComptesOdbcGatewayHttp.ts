import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ComptesOdbcGateway } from "../../application/port/ComptesOdbcGateway";
import type { CompteOdbcEmis, CompteOdbcRattache, ComptesOdbc } from "../../domaine/modele/CompteOdbc";

const COMPTES = "/api/v1/extraction/comptes-odbc";

export class ComptesOdbcGatewayHttp implements ComptesOdbcGateway {
  constructor(private readonly http: ClientHttp) {}

  lister(): Promise<ComptesOdbc> {
    return this.http.lire<ComptesOdbc>(COMPTES);
  }

  creer(libelle: string): Promise<CompteOdbcEmis> {
    return this.http.envoyer<CompteOdbcEmis>(COMPTES, { libelle });
  }

  rattacher(identite: string, libelle: string): Promise<CompteOdbcRattache> {
    return this.http.envoyer<CompteOdbcRattache>(`${COMPTES}/identites-entra`, { identite, libelle });
  }

  renouveler(nom: string): Promise<CompteOdbcEmis> {
    return this.http.envoyer<CompteOdbcEmis>(`${COMPTES}/${encodeURIComponent(nom)}/renouvellement`);
  }

  // Nom dans le corps : celui d'un compte ENTRA est l'adresse professionnelle d'une personne, qu'aucune URL ne doit porter (ST-77).
  async revoquer(nom: string): Promise<void> {
    await this.http.envoyer<unknown>(`${COMPTES}/revocation`, { nom });
  }
}
