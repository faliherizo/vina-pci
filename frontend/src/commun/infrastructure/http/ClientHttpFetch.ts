import type { ClientHttp } from "../../application/port/ClientHttp";
import type { FournisseurJeton } from "../../application/port/FournisseurJeton";
import { ErreurApi, type ErreurDeChamp } from "../../domaine/erreur/ErreursApi";

interface ProblemeDto {
  readonly code?: string;
  readonly erreurs?: readonly ErreurDeChamp[];
}

const CODE_INCONNU = "commun.erreur-interne";

/** `fetch` vers l'API : jeton porteur, langue négociée, problèmes RFC 9457 convertis en {@link ErreurApi}. */
export class ClientHttpFetch implements ClientHttp {
  constructor(
    private readonly session: FournisseurJeton,
    private readonly langue: () => string,
    private readonly transport: typeof fetch = fetch,
  ) {}

  lire<T>(chemin: string): Promise<T> {
    return this.executer<T>(chemin, { method: "GET" });
  }

  envoyer<T>(chemin: string, corps?: unknown): Promise<T> {
    return this.executer<T>(chemin, { method: "POST", body: JSON.stringify(corps ?? {}) });
  }

  private async executer<T>(chemin: string, requete: RequestInit): Promise<T> {
    // Appel détaché : le fetch du navigateur lève « Illegal invocation » s'il est appelé avec ce client pour « this ».
    const transport = this.transport;
    const reponse = await transport(chemin, {
      ...requete,
      headers: {
        Authorization: `Bearer ${this.session.jeton()}`,
        "Accept-Language": this.langue(),
        "Content-Type": "application/json",
      },
    });
    if (!reponse.ok) throw await ClientHttpFetch.probleme(reponse);
    if (reponse.status === 204) return undefined as T;
    return (await reponse.json()) as T;
  }

  private static async probleme(reponse: Response): Promise<ErreurApi> {
    const probleme = (await reponse.json().catch(() => ({}))) as ProblemeDto;
    return new ErreurApi(reponse.status, probleme.code ?? CODE_INCONNU, probleme.erreurs ?? []);
  }
}
