import type { FournisseurIdentite } from "../../application/port/FournisseurIdentite";

/** Stockage de l'onglet (`sessionStorage`). */
export interface StockageOidc {
  getItem(cle: string): string | null;
  setItem(cle: string, valeur: string): void;
  removeItem(cle: string): void;
}

/** Primitives du navigateur, injectées pour les tests : aléa et empreinte SHA-256. */
export interface CryptoOidc {
  aleatoire(octets: number): Uint8Array;
  sha256(texte: string): Promise<Uint8Array>;
}

/** Requête HTTP vers le fournisseur (`fetch` du navigateur). */
export type TransportOidc = (adresse: string, options?: RequestInit) => Promise<Response>;

interface ConfigurationPublique {
  readonly authorization_endpoint: string;
  readonly token_endpoint: string;
}

interface ReponseJeton {
  readonly access_token: string;
  readonly refresh_token?: string;
  readonly refresh_expires_in?: number;
}

export const CLE_DEMANDE = "pci.oidc.demande";
export const CLE_RENOUVELLEMENT = "pci.oidc.renouvellement";
export const CLE_INACTIVITE = "pci.oidc.inactivite";
const INACTIVITE_DEFAUT = 30 * 60_000;

/** Base64 URL sans remplissage (RFC 7636). */
export function base64Url(octets: Uint8Array): string {
  return btoa(String.fromCharCode(...octets)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

/**
 * Flux « authorization code » avec PKCE (S256) auprès du royaume servi sous la même origine (`/oidc`, ADR 0026) : pas de CORS, et
 * l'émetteur du jeton suit l'origine du navigateur.
 */
export class FournisseurIdentiteHttp implements FournisseurIdentite {
  constructor(
    private readonly origine: string,
    private readonly royaume: string,
    private readonly client: string,
    private readonly dependances: { readonly stockage: StockageOidc; readonly crypto: CryptoOidc; readonly transport: TransportOidc },
  ) {}

  async estDisponible(): Promise<boolean> {
    try {
      await this.configuration();
      return true;
    } catch {
      return false;
    }
  }

  async adresseConnexion(retour: string): Promise<string> {
    const configuration = await this.configuration();
    const verificateur = base64Url(this.dependances.crypto.aleatoire(48));
    const etat = base64Url(this.dependances.crypto.aleatoire(24));
    this.dependances.stockage.setItem(CLE_DEMANDE, JSON.stringify({ verificateur, etat, retour }));
    const parametres = new URLSearchParams({ client_id: this.client, response_type: "code", scope: "openid",
      redirect_uri: this.redirection(), state: etat, code_challenge_method: "S256",
      code_challenge: base64Url(await this.dependances.crypto.sha256(verificateur)) });
    return `${configuration.authorization_endpoint}?${parametres.toString()}`;
  }

  async echanger(code: string, etat: string): Promise<{ readonly jeton: string; readonly retour: string }> {
    const demande = JSON.parse(this.dependances.stockage.getItem(CLE_DEMANDE) ?? "{}") as Partial<Record<"verificateur" | "etat" | "retour", string>>;
    this.dependances.stockage.removeItem(CLE_DEMANDE);
    if (demande.etat === undefined || demande.etat !== etat || demande.verificateur === undefined) throw new Error("État de connexion invalide");
    const jeton = await this.jetons({ grant_type: "authorization_code", code, redirect_uri: this.redirection(),
      code_verifier: demande.verificateur });
    return { jeton, retour: demande.retour ?? "/" };
  }

  async renouveler(): Promise<string | null> {
    const renouvellement = this.dependances.stockage.getItem(CLE_RENOUVELLEMENT);
    if (renouvellement === null) return null;
    try {
      return await this.jetons({ grant_type: "refresh_token", refresh_token: renouvellement });
    } catch {
      this.oublier();
      return null;
    }
  }

  inactivite(): number | null {
    const valeur = Number(this.dependances.stockage.getItem(CLE_INACTIVITE));
    return valeur > 0 ? valeur : null;
  }

  oublier(): void {
    this.dependances.stockage.removeItem(CLE_RENOUVELLEMENT);
    this.dependances.stockage.removeItem(CLE_INACTIVITE);
  }

  private async jetons(corps: Readonly<Record<string, string>>): Promise<string> {
    const configuration = await this.configuration();
    const reponse = await this.dependances.transport(configuration.token_endpoint, { method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" }, body: new URLSearchParams({ client_id: this.client, ...corps }) });
    if (!reponse.ok) throw new Error(`Jeton refusé (${String(reponse.status)})`);
    const jetons = await reponse.json() as ReponseJeton;
    if (jetons.refresh_token !== undefined) this.dependances.stockage.setItem(CLE_RENOUVELLEMENT, jetons.refresh_token);
    this.dependances.stockage.setItem(CLE_INACTIVITE, String((jetons.refresh_expires_in ?? INACTIVITE_DEFAUT / 1000) * 1000));
    return jetons.access_token;
  }

  private async configuration(): Promise<ConfigurationPublique> {
    const reponse = await this.dependances.transport(`${this.origine}/oidc/realms/${encodeURIComponent(this.royaume)}/.well-known/openid-configuration`);
    if (!reponse.ok) throw new Error("Fournisseur d'identité indisponible");
    return await reponse.json() as ConfigurationPublique;
  }

  private redirection(): string {
    return `${this.origine}/connexion/organisation`;
  }
}
