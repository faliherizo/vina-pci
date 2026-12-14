import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ComptesOdbcGateway } from "../../application/port/ComptesOdbcGateway";
import type { CompteOdbcEmis, ComptesOdbc } from "../../domaine/modele/CompteOdbc";

const COMPTES = "/api/v1/extraction/comptes-odbc";

export class ComptesOdbcGatewayHttp implements ComptesOdbcGateway {
  constructor(private readonly http: ClientHttp) {}

  lister(): Promise<ComptesOdbc> {
    return this.http.lire<ComptesOdbc>(COMPTES);
  }

  creer(libelle: string): Promise<CompteOdbcEmis> {
    return this.http.envoyer<CompteOdbcEmis>(COMPTES, { libelle });
  }

  renouveler(nom: string): Promise<CompteOdbcEmis> {
    return this.http.envoyer<CompteOdbcEmis>(`${COMPTES}/${encodeURIComponent(nom)}/renouvellement`);
  }

  async revoquer(nom: string): Promise<void> {
    await this.http.envoyer<unknown>(`${COMPTES}/${encodeURIComponent(nom)}/revocation`);
  }
}
