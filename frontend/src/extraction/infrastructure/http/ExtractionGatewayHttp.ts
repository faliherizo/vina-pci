import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ExtractionGateway } from "../../application/port/ExtractionGateway";
import type { CleEmise, NouvelleCle, PageClesExtraction } from "../../domaine/modele/CleExtraction";

const CLES = "/api/v1/extraction/cles";
const TAILLE = 20;

export class ExtractionGatewayHttp implements ExtractionGateway {
  constructor(private readonly http: ClientHttp) {}

  lister(page: number): Promise<PageClesExtraction> {
    return this.http.lire<PageClesExtraction>(`${CLES}?page=${String(page)}&taille=${String(TAILLE)}`);
  }

  /** Durée vide : la durée par défaut du serveur (30 jours). */
  emettre(nouvelle: NouvelleCle): Promise<CleEmise> {
    const jours = nouvelle.joursValidite.trim();
    return this.http.envoyer<CleEmise>(CLES, jours === "" ? { libelle: nouvelle.libelle } : { libelle: nouvelle.libelle, joursValidite: Number(jours) });
  }

  async revoquer(cle: string): Promise<void> {
    await this.http.envoyer<unknown>(`${CLES}/${encodeURIComponent(cle)}/revocation`);
  }
}
