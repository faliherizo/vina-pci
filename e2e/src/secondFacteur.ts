import { createHmac } from "node:crypto";
import type { APIRequestContext, APIResponse } from "@playwright/test";

/** Pas de la politique TOTP des royaumes (ST-73) : 30 s, 6 chiffres, HMAC-SHA1. */
const PAS_SECONDES = 30;

/**
 * Code TOTP (RFC 6238) du secret affiché par la page d'enrôlement de Keycloak : la clé est le texte du secret en UTF-8,
 * tel que Keycloak le conserve. `decalage` en pas de 30 s (le code de l'enrôlement ne se rejoue pas, codeReusable: false).
 */
export function codeTotp(secret: string, instant: Date, decalage = 0): string {
  const compteur = Buffer.alloc(8);
  compteur.writeBigUInt64BE(BigInt(Math.floor(instant.getTime() / 1000 / PAS_SECONDES) + decalage));
  const empreinte = createHmac("sha1", Buffer.from(secret, "utf8")).update(compteur).digest();
  const position = empreinte.readUInt8(empreinte.length - 1) & 0x0f;
  const valeur = (empreinte.readUInt32BE(position) & 0x7fffffff) % 1_000_000;
  return valeur.toString().padStart(6, "0");
}

/** Code à 6 chiffres qu'aucune fenêtre admise (courante, précédente, suivante) ne produit : un refus certain, jamais un hasard heureux. */
export function codeFaux(secret: string, instant: Date): string {
  const admis = new Set([-1, 0, 1].map((decalage) => codeTotp(secret, instant, decalage)));
  let candidat = 0;
  while (admis.has(String(candidat).padStart(6, "0"))) candidat += 1;
  return String(candidat).padStart(6, "0");
}

/** Administration du fournisseur d'identité de la pile : jamais publiée par nginx, atteinte directement. */
export interface AdministrationOidc {
  readonly adresse: string;
  readonly royaume: string;
  readonly identifiant: string;
  readonly motDePasse: string;
}

/** Retire le second facteur du compte : la connexion suivante redemande l'enrôlement (comme après la perte d'un appareil). */
export async function oublierSecondFacteur(requete: APIRequestContext, administration: AdministrationOidc, compte: string): Promise<void> {
  const jeton = await jetonAdministration(requete, administration);
  const entetes = { Authorization: `Bearer ${jeton}` };
  const racine = `${administration.adresse}/admin/realms/${administration.royaume}/users`;
  const comptes = await (verifiee(await requete.get(`${racine}?exact=true&username=${encodeURIComponent(compte)}`, { headers: entetes })))
    .json() as { readonly id: string }[];
  const identifiant = comptes[0]?.id;
  if (identifiant === undefined) return;
  const justificatifs = await (verifiee(await requete.get(`${racine}/${identifiant}/credentials`, { headers: entetes }))).json() as
    { readonly id: string; readonly type: string }[];
  for (const justificatif of justificatifs.filter((candidat) => candidat.type === "otp")) {
    verifiee(await requete.delete(`${racine}/${identifiant}/credentials/${justificatif.id}`, { headers: entetes }));
  }
}

/** Un refus de l'administration laisserait le second facteur en place et ferait échouer le test plus loin, pour une autre raison. */
function verifiee(reponse: APIResponse): APIResponse {
  if (!reponse.ok()) throw new Error(`Administration du fournisseur d'identité refusée : ${String(reponse.status())} ${reponse.url()}`);
  return reponse;
}

async function jetonAdministration(requete: APIRequestContext, administration: AdministrationOidc): Promise<string> {
  const reponse = await requete.post(`${administration.adresse}/realms/master/protocol/openid-connect/token`, {
    form: { grant_type: "password", client_id: "admin-cli", username: administration.identifiant, password: administration.motDePasse },
  });
  return ((await verifiee(reponse).json()) as { readonly access_token: string }).access_token;
}
