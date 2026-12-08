import { execFileSync } from "node:child_process";
import { fileURLToPath } from "node:url";
import type { APIRequestContext } from "./session";
import type { PatientGabarit } from "./donnees";

const OUTIL_JETON = fileURLToPath(new URL("../../backend/outils/jeton-dev.sh", import.meta.url));

/** API visée : celle que lance Playwright (8092) ou celle de la pile conteneurisée (`PCI_E2E_API`, docker-compose.yml). */
export const ADRESSE_API = process.env["PCI_E2E_API"] ?? "http://localhost:8092";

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
  const reponse = await api.post(`${ADRESSE_API}/api/v1/patients`, {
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
  const reponse = await api.post(`${ADRESSE_API}/api/v1/referentiels/types-identifiant`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: type,
  });
  if (![201, 409].includes(reponse.status())) throw new Error(`Type refusé : ${String(reponse.status())} ${await reponse.text()}`);
}

/** Crée une installation par l'API (Arrange) et renvoie son identifiant. */
export async function creerInstallation(api: APIRequestContext, tenant: string, code: string, nom: string): Promise<string> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/installations`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { code, nom, activeDu: "2020-01-01" },
  });
  if (reponse.status() !== 201) throw new Error(`Installation refusée : ${String(reponse.status())} ${await reponse.text()}`);
  return ((await reponse.json()) as { id: string }).id;
}

const CATALOGUES = "/api/v1/referentiels/catalogues";

/**
 * Installation fixe du tenant de démonstration, avec ses unités et son connecteur ADT (créés au premier tir, réutilisés ensuite) :
 * les scénarios récents ne multiplient plus les installations, référentiel borné à 200 par tenant.
 */
export async function installationFixe(api: APIRequestContext, tenant: string,
  fixe: { readonly code: string; readonly nom: string; readonly unites: readonly { readonly code: string; readonly nom: string }[];
    readonly connecteur?: Omit<ConnecteurDemande, "installationId"> }): Promise<string> {
  const id = await creerOuRetrouver(api, tenant, { creation: "/api/v1/installations", liste: "/api/v1/installations" },
    { code: fixe.code, nom: fixe.nom, activeDu: "2020-01-01" });
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  for (const unite of fixe.unites) {
    const reponse = await api.post(`${ADRESSE_API}/api/v1/installations/${id}/unites`, { headers: autorisation, data: unite });
    if (![201, 409].includes(reponse.status())) throw new Error(`Unité refusée : ${String(reponse.status())}`);
  }
  if (fixe.connecteur !== undefined) {
    const reponse = await api.post(`${ADRESSE_API}/api/v1/integration/connecteurs`, { headers: autorisation,
      data: { ...fixe.connecteur, installationId: id } });
    if (![201, 409].includes(reponse.status())) throw new Error(`Connecteur refusé : ${String(reponse.status())}`);
  }
  return id;
}

async function creer(api: APIRequestContext, tenant: string, chemin: string, corps: Readonly<Record<string, unknown>>): Promise<string> {
  const reponse = await api.post(`${ADRESSE_API}${chemin}`, { headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: corps });
  if (reponse.status() !== 201) throw new Error(`Création refusée (${chemin}) : ${String(reponse.status())} ${await reponse.text()}`);
  return ((await reponse.json()) as { id: string }).id;
}

/** Crée un catalogue par l'API (Arrange) et renvoie son identifiant. */
export function creerCatalogue(api: APIRequestContext, tenant: string, code: string, libelle: string): Promise<string> {
  return creer(api, tenant, CATALOGUES, { code, libelles: { "fr-CA": libelle } });
}

/** Catalogue visé par une préparation : contexte de requête, tenant et identifiant du catalogue. */
export interface CatalogueCible { readonly api: APIRequestContext; readonly tenant: string; readonly catalogue: string }

/** Ajoute une valeur en vigueur depuis 2020 (Arrange) et renvoie son identifiant. */
export function creerValeur(cible: CatalogueCible, code: string, libelle: string): Promise<string> {
  return creer(cible.api, cible.tenant, `${CATALOGUES}/${cible.catalogue}/valeurs`,
    { code, libelles: { "fr-CA": libelle }, effetDu: "2020-01-01" });
}

/** Crée une correspondance en vigueur depuis 2020 (Arrange) et renvoie son identifiant. */
export function creerCorrespondance(cible: CatalogueCible, origine: { readonly systemeSource: string; readonly codeSource: string },
  valeurId: string): Promise<string> {
  return creer(cible.api, cible.tenant, `${CATALOGUES}/${cible.catalogue}/correspondances`, { ...origine, valeurId, effetDu: "2020-01-01" });
}

/** Jeton d'un utilisateur précis du tenant : ses droits sont ceux des rôles qui lui sont attribués (MT-07). */
export function jetonSujet(tenant: string, sujet: string): string {
  return execFileSync(OUTIL_JETON, [tenant], { encoding: "utf-8", env: { ...process.env, SUJET: sujet } }).trim();
}

/** Jeton d'un opérateur de plateforme nommé, avec ses permissions : deux opérateurs distincts pour la double validation (MT-09 b). */
export function jetonOperateur(sujet: string, permissions: readonly string[]): string {
  return execFileSync(OUTIL_JETON, ["--plateforme", permissions.join(",")], { encoding: "utf-8", env: { ...process.env, SUJET: sujet } }).trim();
}

/** Jeton d'opérateur de la console plateforme (ADR 0011) : portée « plateforme », sans tenant. */
export function jetonPlateforme(): string {
  return execFileSync(OUTIL_JETON, ["--plateforme"], { encoding: "utf-8" }).trim();
}

/** Crée une unité dans une installation par l'API (Arrange). */
export async function creerUnite(api: APIRequestContext, tenant: string, installation: string,
  unite: { readonly code: string; readonly nom: string }): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/installations/${installation}/unites`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: unite,
  });
  if (reponse.status() !== 201) throw new Error(`Unité refusée : ${String(reponse.status())} ${await reponse.text()}`);
}

/** Dépose un message HL7 v2 au connecteur, comme le moteur d'interface du tenant (ST-01). */
export function envoyerHl7(api: APIRequestContext, tenant: string, connecteur: string, message: string) {
  return api.post(`${ADRESSE_API}/api/v1/integration/connecteurs/${encodeURIComponent(connecteur)}/messages`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}`, "Content-Type": "text/plain" }, data: message,
  });
}

/** Identifiant du patient portant ce numéro de dossier (recherche par empreinte), s'il existe. */
export function patientDuDossier(api: APIRequestContext, tenant: string, dossier: string): Promise<string | undefined> {
  return patientDeLIdentifiant(api, tenant, { codeType: "DOSSIER", valeur: dossier });
}

/** Identifiant du patient portant cet identifiant d'un type donné (recherche par empreinte), s'il existe. */
export async function patientDeLIdentifiant(api: APIRequestContext, tenant: string,
  identifiant: { readonly codeType: string; readonly valeur: string }): Promise<string | undefined> {
  const recherche = await api.post(`${ADRESSE_API}/api/v1/patients/recherches`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { identifiant },
  });
  return ((await recherche.json()) as { elements: { id: string }[] }).elements[0]?.id;
}

/** Séjours du patient portant ce numéro de dossier. */
export async function sejoursDuDossier(api: APIRequestContext, tenant: string, dossier: string): Promise<unknown[]> {
  const patient = await patientDuDossier(api, tenant, dossier);
  if (patient === undefined) return [];
  return (await (await api.get(`${ADRESSE_API}/api/v1/patients/${patient}/sejours`,
    { headers: { Authorization: `Bearer ${jeton(tenant)}` } })).json()) as unknown[];
}

/** Résultats de laboratoire du patient portant ce numéro de dossier (ST-01 bis), chacun avec ses versions. */
export async function resultatsDuDossier(api: APIRequestContext, tenant: string, dossier: string): Promise<unknown[]> {
  const patient = await patientDuDossier(api, tenant, dossier);
  if (patient === undefined) return [];
  const reponse = await api.get(`${ADRESSE_API}/api/v1/patients/${patient}/resultats`,
    { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { elements: unknown[] }).elements;
}

/** Crée, ou retrouve s'il existe (409), l'élément de ce code renvoyé par la liste (préparation partagée et idempotente). */
async function creerOuRetrouver(api: APIRequestContext, tenant: string, chemins: { readonly creation: string; readonly liste: string },
  corps: Readonly<Record<string, unknown>>): Promise<string> {
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  const reponse = await api.post(`${ADRESSE_API}${chemins.creation}`, { headers: autorisation, data: corps });
  if (reponse.status() === 201) return ((await reponse.json()) as { id: string }).id;
  if (reponse.status() !== 409) throw new Error(`Création refusée (${chemins.creation}) : ${String(reponse.status())}`);
  const lecture = await api.get(`${ADRESSE_API}${chemins.liste}`, { headers: autorisation });
  const liste = (await lecture.json()) as { id: string; code: string }[] | { elements?: { id: string; code: string }[] };
  const elements = Array.isArray(liste) ? liste : liste.elements;
  if (elements === undefined) throw new Error(`Liste illisible après un 409 (${chemins.liste}) : ${String(lecture.status())}`);
  const trouve = elements.find((element) => element.code === corps["code"]);
  if (trouve === undefined) throw new Error(`Élément ${String(corps["code"])} introuvable après un 409`);
  return trouve.id;
}

/** Catalogue fixe du tenant (créé au premier tir, réutilisé ensuite). */
export function catalogueFixe(api: APIRequestContext, tenant: string, code: string, libelle: string): Promise<string> {
  return creerOuRetrouver(api, tenant, { creation: CATALOGUES, liste: CATALOGUES }, { code, libelles: { "fr-CA": libelle } });
}

/** Valeur fixe d'un catalogue, en vigueur depuis 2020 (créée au premier tir, réutilisée ensuite). */
export function valeurDuCatalogue(cible: CatalogueCible, valeur: { readonly code: string; readonly libelle: string }): Promise<string> {
  const chemin = `${CATALOGUES}/${cible.catalogue}/valeurs`;
  return creerOuRetrouver(cible.api, cible.tenant, { creation: chemin, liste: `${chemin}?taille=100` },
    { code: valeur.code, libelles: { "fr-CA": valeur.libelle }, effetDu: "2020-01-01" });
}

/** Valeur fixe d'un catalogue et sa correspondance depuis le système source (créées au premier tir, réutilisées ensuite). */
export async function valeurFixe(cible: CatalogueCible, valeur: { readonly code: string; readonly libelle: string;
  readonly codeSource: string }, systemeSource: string): Promise<string> {
  const id = await valeurDuCatalogue(cible, valeur);
  const reponse = await cible.api.post(`${ADRESSE_API}${CATALOGUES}/${cible.catalogue}/correspondances`, {
    headers: { Authorization: `Bearer ${jeton(cible.tenant)}` },
    data: { systemeSource, codeSource: valeur.codeSource, valeurId: id, effetDu: "2020-01-01" },
  });
  if (![201, 409].includes(reponse.status())) throw new Error(`Correspondance refusée : ${String(reponse.status())}`);
  return id;
}

/** Désigne les catalogues et les codes d'observation du laboratoire du tenant (ST-01 bis). */
export async function designerLaboratoire(api: APIRequestContext, tenant: string, designation: Readonly<Record<string, unknown>>):
Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/laboratoire/parametres`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: designation,
  });
  if (reponse.status() !== 204) throw new Error(`Désignation refusée : ${String(reponse.status())} ${await reponse.text()}`);
}

export interface ConnecteurDemande {
  readonly code: string; readonly nom: string; readonly systemeSource: string; readonly installationId: string;
  readonly typeDossier: string; readonly typeProvincial?: string; readonly installationParMessage?: boolean;
}

/** Crée un connecteur par l'API (Arrange). */
export async function creerConnecteur(api: APIRequestContext, tenant: string, demande: ConnecteurDemande): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/integration/connecteurs`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: demande,
  });
  if (reponse.status() !== 201) throw new Error(`Connecteur refusé : ${String(reponse.status())} ${await reponse.text()}`);
}

/** Crée un patient portant ce NAM (Arrange) et renvoie son identifiant. */
export async function creerPatientAuNam(api: APIRequestContext, tenant: string,
  patient: { readonly nom: string; readonly prenom: string; readonly dateNaissance: string; readonly nam: string }): Promise<string> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/patients`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` },
    data: { nom: patient.nom, prenom: patient.prenom, dateNaissance: patient.dateNaissance,
      identifiants: [{ codeType: "NAM", valeur: patient.nam }] },
  });
  if (reponse.status() !== 201) throw new Error(`Création du patient refusée : ${String(reponse.status())} ${await reponse.text()}`);
  return ((await reponse.json()) as { id: string }).id;
}

/** Lève une précaution par l'API, comme un second utilisateur (CA-6). */
export function leverPrecaution(api: APIRequestContext, tenant: string, cible: { readonly patient: string; readonly precaution: string },
  levee: Readonly<Record<string, string>>) {
  return api.post(`${ADRESSE_API}/api/v1/patients/${cible.patient}/precautions/${cible.precaution}/levee`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: levee,
  });
}

/** Précautions du patient lues par l'API (vérification). */
export async function precautionsDuPatient(api: APIRequestContext, tenant: string, patient: string): Promise<{ id: string }[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/patients/${patient}/precautions`,
    { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { elements: { id: string }[] }).elements;
}

/** Désigne, dans le référentiel du tenant, le catalogue des chirurgiens (ST-37, rôle « exposition.chirurgien »). */
export async function designerChirurgiens(api: APIRequestContext, tenant: string, catalogue: string): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/referentiels/designations`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { role: "exposition.chirurgien", catalogueId: catalogue },
  });
  if (reponse.status() !== 204) throw new Error(`Désignation refusée : ${String(reponse.status())} ${await reponse.text()}`);
}

/** Désigne le catalogue des programmes de surveillance du tenant (ST-03). */
export async function designerProgrammes(api: APIRequestContext, tenant: string, catalogue: string): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/surveillance/parametres`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { catalogueProgrammesId: catalogue },
  });
  if (reponse.status() !== 204) throw new Error(`Désignation refusée : ${String(reponse.status())} ${await reponse.text()}`);
}

/** Identifiant de la définition de surveillance de ce code. */
export async function definitionDuCode(api: APIRequestContext, tenant: string, code: string): Promise<string | undefined> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/surveillance/definitions`, { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { id: string; code: string }[]).find((definition) => definition.code === code)?.id;
}

/** Publie le brouillon d'une définition avec le jeton d'un autre sujet que son auteur (ST-03, règle 2). */
export function publierDefinition(api: APIRequestContext, jetonApprobateur: string, definition: string, effetDu: string) {
  return api.post(`${ADRESSE_API}/api/v1/surveillance/definitions/${definition}/publication`, {
    headers: { Authorization: `Bearer ${jetonApprobateur}` }, data: { effetDu },
  });
}

/** Cas candidats récents (100 au plus) de ce patient pour cette définition. */
export async function casDuPatient(api: APIRequestContext, tenant: string, cible: { readonly patient: string; readonly definition: string }):
Promise<unknown[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/surveillance/cas?taille=100`, { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { elements: { patientId: string; detection?: { definitionId: string } | null }[] }).elements
    .filter((cas) => cas.patientId === cible.patient && cas.detection?.definitionId === cible.definition);
}

/** Cas d'un patient lus par l'API (vérification, ST-02). */
export async function casDeclaresDuPatient(api: APIRequestContext, tenant: string, patient: string):
Promise<{ id: string; version: number; etatId?: string | null; debut: string }[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/surveillance/cas?patientId=${patient}`,
    { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { elements: { id: string; version: number; etatId?: string | null; debut: string }[] }).elements;
}

/** Déclaration d'un cas de surveillance par l'API (Arrange, ST-06) ; rend son identifiant. */
export function declarerCas(api: APIRequestContext, tenant: string,
  cas: { readonly patientId: string; readonly programmeId: string; readonly installationId: string; readonly debut: string }): Promise<string> {
  return creer(api, tenant, "/api/v1/surveillance/cas", cas);
}

/** Création d'un indicateur par l'API (Arrange, ST-16 b) ; rend son identifiant. */
export function creerIndicateur(api: APIRequestContext, tenant: string, indicateur: Readonly<Record<string, unknown>>): Promise<string> {
  return creer(api, tenant, "/api/v1/analytique/indicateurs", indicateur);
}

/** Décision sur un cas par l'API, comme une seconde personne (ST-02, CA-4). */
export function deciderCas(api: APIRequestContext, tenant: string, cas: string, decision: Readonly<Record<string, unknown>>) {
  return api.post(`${ADRESSE_API}/api/v1/surveillance/cas/${cas}/decisions`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: decision,
  });
}


/** Rôle du tenant créé par l'API (Arrange, EF-017) ; rend son identifiant. */
export function creerRole(api: APIRequestContext, tenant: string, role: { readonly code: string; readonly nom: string;
  readonly permissions: readonly string[] }): Promise<string> {
  return creer(api, tenant, "/api/v1/acces/roles", role);
}

/** Utilisateur inscrit au tenant par l'API (Arrange, EF-017) ; rend son identifiant. */
export function inscrireUtilisateur(api: APIRequestContext, tenant: string, utilisateur: { readonly sujet: string; readonly nomAffiche: string }):
Promise<string> {
  return creer(api, tenant, "/api/v1/acces/utilisateurs", utilisateur);
}

/** Attribution d'un rôle, limitée à une installation quand `installationId` est donné (MT-07 CA-2, EF-017). */
export function attribuerRole(api: APIRequestContext, tenant: string, utilisateur: string,
  attribution: { readonly roleId: string; readonly installationId?: string }): Promise<string> {
  return creer(api, tenant, `/api/v1/acces/utilisateurs/${utilisateur}/attributions`, attribution);
}

/** Définition de surveillance demandée : code fixe, programme, organisme, spécimen et délai nosocomial (heures). */
export interface DefinitionDemandee {
  readonly code: string; readonly libelle: string; readonly programmeId: string; readonly organismeId: string;
  readonly specimenId: string; readonly heures: number;
}

/** Définition créée par l'administratrice avec sa version 1 en brouillon, non publiée (EF-019, EFT-004) ; rend son identifiant. */
export async function definitionRedigee(api: APIRequestContext, tenant: string, definition: DefinitionDemandee): Promise<string> {
  const id = await creer(api, tenant, "/api/v1/surveillance/definitions",
    { code: definition.code, libelles: { "fr-CA": definition.libelle }, programmeId: definition.programmeId });
  const version = await api.post(`${ADRESSE_API}/api/v1/surveillance/definitions/${id}/versions`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { criteres: [{ type: "ORGANISME", valeurs: [definition.organismeId] },
      { type: "SPECIMEN", valeurs: [definition.specimenId] }, { type: "DELAI_ADMISSION", heures: definition.heures }] },
  });
  if (version.status() !== 200) throw new Error(`Version refusée : ${String(version.status())} ${await version.text()}`);
  return id;
}

/**
 * Définition fixe du tenant (ST-03) : rédigée par l'administratrice, publiée en vigueur depuis 2020 par l'approbateur au premier tir,
 * réutilisée ensuite ; rend son identifiant.
 */
export async function definitionFixe(api: APIRequestContext, tenant: string, definition: DefinitionDemandee, approbateur: string):
Promise<string> {
  const existante = await definitionDuCode(api, tenant, definition.code);
  if (existante !== undefined) return existante;
  const id = await definitionRedigee(api, tenant, definition);
  const publication = await publierDefinition(api, jetonSujet(tenant, approbateur), id, "2020-01-01");
  if (publication.status() !== 200) throw new Error(`Publication refusée : ${String(publication.status())} ${await publication.text()}`);
  return id;
}

/**
 * Intervention déclarée dans la fiche par l'API (Arrange, ST-21) : type d'exposition, installation, début et précisions ; le chirurgien
 * est une valeur du catalogue désigné (ST-37).
 */
export function declarerIntervention(api: APIRequestContext, tenant: string, patient: string,
  intervention: { readonly typeId: string; readonly installationId: string; readonly debut: string; readonly chirurgienId: string;
    readonly typeChirurgie: string }): Promise<string> {
  return creer(api, tenant, `/api/v1/patients/${patient}/expositions`, intervention);
}

/** Décès déclaré par l'API (Arrange, ST-22). */
export function declarerDeces(api: APIRequestContext, tenant: string, patient: string,
  deces: { readonly installationId: string; readonly date: string; readonly cause: string; readonly imputabilite: string }): Promise<string> {
  return creer(api, tenant, `/api/v1/patients/${patient}/deces`, deces);
}

/** Catalogue des types d'exposition désigné et modes de dénombrement (Arrange, ST-03 bis et ST-21 : mêmes valeurs à chaque tir). */
export async function parametrerExpositions(api: APIRequestContext, tenant: string,
  parametres: { readonly catalogue: string; readonly modes: readonly { readonly typeId: string; readonly mode: string }[] }): Promise<void> {
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  const designation = await api.post(`${ADRESSE_API}/api/v1/expositions/parametres/catalogue`, { headers: autorisation,
    data: { catalogueTypesId: parametres.catalogue } });
  const modes = await api.post(`${ADRESSE_API}/api/v1/expositions/parametres/denombrements`, { headers: autorisation,
    data: { denombrements: parametres.modes } });
  if (![200, 204].includes(designation.status()) || ![200, 204].includes(modes.status())) {
    throw new Error(`Paramètres d'exposition refusés : ${String(designation.status())} ${String(modes.status())}`);
  }
}

/** Désigne le catalogue des types d'exposition du tenant (Arrange, ST-46 : les actes reçus s'y traduisent). */
export async function designerCatalogueExpositions(api: APIRequestContext, tenant: string, catalogue: string): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/expositions/parametres/catalogue`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { catalogueTypesId: catalogue },
  });
  if (![200, 204].includes(reponse.status())) throw new Error(`Désignation refusée : ${String(reponse.status())}`);
}

/** Types d'identifiant du tenant, avec leur état d'activation et la justification enregistrée (EF-027). */
export async function typesIdentifiant(api: APIRequestContext, tenant: string):
Promise<{ id: string; code: string; estActif: boolean; justificationActivation?: string | null }[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/referentiels/types-identifiant`, { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return (await reponse.json()) as { id: string; code: string; estActif: boolean; justificationActivation?: string | null }[];
}
