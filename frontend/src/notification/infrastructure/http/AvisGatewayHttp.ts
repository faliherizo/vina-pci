import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { AvisGateway } from "../../application/port/AvisGateway";
import type { PageAvis } from "../../domaine/modele/Avis";

const AVIS = "/api/v1/notifications/avis";
const TAILLE = 20;

export class AvisGatewayHttp implements AvisGateway {
  constructor(private readonly http: ClientHttp) {}

  lister(page: number): Promise<PageAvis> {
    return this.http.lire<PageAvis>(`${AVIS}?page=${String(page)}&taille=${String(TAILLE)}`);
  }

  async nonLus(): Promise<number> {
    return (await this.http.lire<{ nombre: number }>(`${AVIS}/non-lus`)).nombre;
  }

  async lire(avis: string): Promise<void> {
    await this.http.envoyer<unknown>(`${AVIS}/${encodeURIComponent(avis)}/lecture`);
  }

  async toutLire(): Promise<void> {
    await this.http.envoyer<unknown>(`${AVIS}/lecture`);
  }
}
