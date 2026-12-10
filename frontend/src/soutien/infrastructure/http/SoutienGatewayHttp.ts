import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { SoutienGateway } from "../../application/port/SoutienGateway";
import type { Billet, NouveauBillet, PageBillets } from "../../domaine/modele/Billet";
import { versAdresseDonnees } from "../navigateur/LectureImageNavigateur";

const BILLETS = "/api/v1/soutien/billets";
const TAILLE = 20;

const chemin = (id: string) => `${BILLETS}/${encodeURIComponent(id)}`;

export class SoutienGatewayHttp implements SoutienGateway {
  constructor(private readonly http: ClientHttp) {}

  async signaler(nouveau: NouveauBillet): Promise<string> {
    const { capture, ...saisie } = nouveau;
    const corps = { ...saisie, capture: capture?.base64 ?? null, typeCapture: capture?.type ?? null };
    return (await this.http.envoyer<{ readonly id: string }>(BILLETS, corps)).id;
  }

  mesBillets(page: number): Promise<PageBillets> {
    return this.http.lire<PageBillets>(`${BILLETS}?page=${String(page)}&taille=${String(TAILLE)}`);
  }

  monBillet(id: string): Promise<Billet> {
    return this.http.lire<Billet>(chemin(id));
  }

  async repondreAuSoutien(id: string, texte: string): Promise<void> {
    await this.http.envoyer<unknown>(`${chemin(id)}/messages`, { texte });
  }

  async maCapture(id: string): Promise<string> {
    return versAdresseDonnees((await this.http.telecharger(`${chemin(id)}/capture`)).contenu);
  }
}
