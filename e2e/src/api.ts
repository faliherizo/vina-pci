import { execFileSync } from "node:child_process";
import { fileURLToPath } from "node:url";
import type { APIRequestContext } from "@playwright/test";
import type { PatientGabarit } from "./donnees";

const OUTIL_JETON = fileURLToPath(new URL("../../backend/outils/jeton-dev.sh", import.meta.url));

/** Jeton de développement (profil local) du tenant de démonstration, avec toutes les permissions du squelette. */
export function jeton(tenant: string): string {
  return execFileSync(OUTIL_JETON, [tenant], { encoding: "utf-8" }).trim();
}

let sequence = 0;

/** Valeur unique au tir : chaque « # » du gabarit reçoit un chiffre dérivé de l'horloge, du processus et d'un compteur. */
export function valeurUnique(gabarit: string): string {
  sequence += 1;
  const chiffres = `${String(Date.now())}${String(process.pid)}${String(sequence)}`.split("").reverse().join("");
  let rang = 0;
  return gabarit.replace(/#/g, () => chiffres[rang++ % chiffres.length] ?? "0");
}

/** Nom unique au tir (lettres seulement, pour rester recherchable par préfixe). */
export function nomUnique(gabarit: string): string {
  return `${gabarit}${valeurUnique("######").replace(/\d/g, (chiffre) => String.fromCharCode(97 + Number(chiffre)))}`;
}

export interface PatientCree { readonly id: string; readonly nom: string; readonly valeurs: readonly string[] }

/** Prépare un patient par l'API (Arrange) ; l'interface est testée, pas réutilisée pour préparer. */
export async function creerPatient(api: APIRequestContext, tenant: string, gabarit: PatientGabarit): Promise<PatientCree> {
  const nom = nomUnique(gabarit.gabaritNom);
  const valeurs = gabarit.identifiants.map((identifiant) => valeurUnique(identifiant.gabaritValeur));
  const reponse = await api.post("http://localhost:8092/api/v1/patients", {
    headers: { Authorization: `Bearer ${jeton(tenant)}` },
    data: {
      nom, prenom: gabarit.prenom, dateNaissance: gabarit.dateNaissance,
      identifiants: gabarit.identifiants.map((identifiant, rang) => ({
        codeType: identifiant.codeType, installationId: identifiant.installationId, valeur: valeurs[rang],
      })),
    },
  });
  if (reponse.status() !== 201) throw new Error(`Création du patient refusée : ${String(reponse.status())} ${await reponse.text()}`);
  const corps = (await reponse.json()) as { id: string };
  return { id: corps.id, nom, valeurs };
}

/** Forme normalisée d'une valeur, comme le référentiel la conserve (sans espaces, points ni tirets ; majuscules). */
export function normaliser(valeur: string): string {
  return valeur.replace(/[\s.-]/g, "").toUpperCase();
}

/** Affichage masqué attendu : jamais plus de la moitié de la valeur visible (ValeurMasquee côté serveur). */
export function masque(valeur: string, visibles: number): string {
  const normalisee = normaliser(valeur);
  const montres = Math.min(visibles, Math.floor(normalisee.length / 2));
  return "•".repeat(normalisee.length - montres) + normalisee.slice(normalisee.length - montres);
}

/** Configure un type d'identifiant dans un tenant (Arrange) ; déjà présent (409) = déjà configuré. */
export async function configurerType(api: APIRequestContext, tenant: string, type: Readonly<Record<string, unknown>>): Promise<void> {
  const reponse = await api.post("http://localhost:8092/api/v1/referentiels/types-identifiant", {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: type,
  });
  if (![201, 409].includes(reponse.status())) throw new Error(`Type refusé : ${String(reponse.status())} ${await reponse.text()}`);
}
