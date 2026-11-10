/** Transport HTTP vers l'API : seuls les adaptateurs de `infrastructure/http` l'utilisent. */
export interface ClientHttp {
  lire<T>(chemin: string): Promise<T>;
  envoyer<T>(chemin: string, corps?: unknown): Promise<T>;
}
