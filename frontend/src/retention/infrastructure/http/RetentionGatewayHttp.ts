import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { RetentionGateway } from "../../application/port/RetentionGateway";
import type { DureesRetention, PagePurges } from "../../domaine/modele/Retention";

const RACINE = "/api/v1/retention";
const TAILLE = 20;

export class RetentionGatewayHttp implements RetentionGateway {
  constructor(private readonly http: ClientHttp) {}

  lireDurees(): Promise<DureesRetention> {
    return this.http.lire<DureesRetention>(`${RACINE}/politique`);
  }

  async definirDurees(durees: Readonly<Record<string, number>>): Promise<void> {
    await this.http.envoyer<unknown>(`${RACINE}/politique`, { durees });
  }

  listerPurges(page: number): Promise<PagePurges> {
    return this.http.lire<PagePurges>(`${RACINE}/purges?page=${String(page)}&taille=${String(TAILLE)}`);
  }
}
