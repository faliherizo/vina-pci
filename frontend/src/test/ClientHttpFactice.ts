import type { ClientHttp } from "../commun/application/port/ClientHttp";

/** Client HTTP factice : répond selon le chemin, mémorise les appels (chemin, corps). */
export class ClientHttpFactice implements ClientHttp {
  readonly appels: { chemin: string; corps?: unknown }[] = [];

  constructor(private readonly reponses: Readonly<Record<string, (corps?: unknown) => unknown>>) {}

  lire<T>(chemin: string): Promise<T> {
    return this.repondre<T>(chemin);
  }

  envoyer<T>(chemin: string, corps?: unknown): Promise<T> {
    return this.repondre<T>(chemin, corps);
  }

  private repondre<T>(chemin: string, corps?: unknown): Promise<T> {
    this.appels.push({ chemin, corps });
    const reponse = this.reponses[chemin];
    if (reponse === undefined) return Promise.reject(new Error(`Chemin inattendu : ${chemin}`));
    try {
      return Promise.resolve(reponse(corps) as T);
    } catch (erreur) {
      return Promise.reject(erreur instanceof Error ? erreur : new Error(String(erreur)));
    }
  }
}
