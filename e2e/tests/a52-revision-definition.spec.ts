// Catalogue de travail, exigences prouvées ici : EFT-004 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  ADRESSE_API, casDuPatient, definitionDuCode, definitionRedigee, jeton, jetonSujet, publierDefinition, type DefinitionDemandee,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { A51, A52 } from "../src/donnees";
import { filtrerListe } from "../src/listes";
import { admettreEtTransmettre, referencesDuProgramme, type ReferencesProgramme } from "../src/surveillance";

const JOUR_MS = 24 * 3600 * 1000;

interface Version { readonly numero: number; readonly effetDu?: string | null }

/** Versions de la définition, lues par l'API. */
async function versions(request: APIRequestContext, id: string): Promise<readonly Version[]> {
  const reponse = await request.get(`${ADRESSE_API}/api/v1/surveillance/definitions`, { headers: { Authorization: `Bearer ${jeton(A52.tenant)}` } });
  return ((await reponse.json()) as { id: string; versions: Version[] }[]).find((definition) => definition.id === id)?.versions ?? [];
}

/** Jour qui suit la dernière date d'effet publiée (une date d'effet doit suivre la précédente), ou la première date du jeu. */
async function effetSuivant(request: APIRequestContext, id: string): Promise<string> {
  const effets = (await versions(request, id)).flatMap((version) => (version.effetDu ? [version.effetDu] : [])).sort();
  const derniere = effets.at(-1);
  if (derniere === undefined) return A52.premierEffet;
  return new Date(Date.parse(`${derniere}T00:00:00Z`) + JOUR_MS).toISOString().slice(0, 10);
}

/** Demande de version sur les références du programme, avec ce délai nosocomial. */
function demande(code: string, references: ReferencesProgramme, heures: number): DefinitionDemandee {
  return { code, libelle: A52.definition.libelle, ...references, heures };
}

/**
 * Définition fixe du projet dont la version en vigueur exige le délai de 48 h : rédigée par l'administratrice (création au premier tir,
 * nouvelle version ensuite) puis publiée par l'approbateur au jour d'effet suivant ; rend son code et son identifiant.
 */
async function regleEnVigueur(request: APIRequestContext, projet: string): Promise<{ readonly code: string; readonly id: string }> {
  const references = await referencesDuProgramme(request, A52.programme);
  const code = `${A52.definition.prefixeCode}${projet.toLowerCase().replace(/[^a-z0-9]+/g, "-")}`;
  const existante = await definitionDuCode(request, A52.tenant, code);
  const id = existante ?? await definitionRedigee(request, A52.tenant, demande(code, references, A52.heures.enVigueur));
  if (existante !== undefined) await redigerParLApi(request, id, demande(code, references, A52.heures.enVigueur));
  const publication = await publierDefinition(request, jetonSujet(A52.tenant, A51.approbateur), id, await effetSuivant(request, id));
  expect(publication.status(), "publication de la version en vigueur").toBe(200);
  return { code, id };
}

/** Nouvelle version rédigée par l'administratrice (remplace un brouillon resté d'un tir interrompu). */
async function redigerParLApi(request: APIRequestContext, id: string, version: DefinitionDemandee): Promise<void> {
  const reponse = await request.post(`${ADRESSE_API}/api/v1/surveillance/definitions/${id}/versions`, {
    headers: { Authorization: `Bearer ${jeton(A52.tenant)}` }, data: { criteres: [{ type: "ORGANISME", valeurs: [version.organismeId] },
      { type: "SPECIMEN", valeurs: [version.specimenId] }, { type: "DELAI_ADMISSION", heures: version.heures }] } });
  expect(reponse.status(), "rédaction de la version en vigueur").toBe(200);
}

/** Version adaptée aux normes de l'organisme, rédigée à l'écran par l'administratrice (session de démonstration). */
async function adapterALEcran(page: Page, code: string): Promise<void> {
  await page.goto("/administration/surveillance");
  await filtrerListe(page, code);
  await page.getByRole("button", { name: `Rédiger une version de ${code}` }).click();
  const version = page.getByRole("dialog");
  await version.getByRole("checkbox", { name: `${A52.organisme.code} — ${A52.organisme.libelle}`, exact: true }).check();
  await version.getByRole("checkbox", { name: `${A52.programme.specimen.code} — ${A52.programme.specimen.libelle}`, exact: true }).check();
  await version.getByLabel("Délai minimal depuis l'admission (heures)").fill(A52.heures.adaptee);
  await verifierConformite(page);
  await version.getByRole("button", { name: "Enregistrer le brouillon" }).click();
  await expect(version).toBeHidden();
}

/** Onglet de l'approbateur : une autre personne que l'autrice du brouillon (ST-03, règle 2). */
async function ongletApprobateur(page: Page): Promise<Page> {
  const onglet = await page.context().newPage();
  await onglet.addInitScript((valeur) => { sessionStorage.setItem("pci.jeton-developpement", valeur); }, jetonSujet(A52.tenant, A51.approbateur));
  return onglet;
}

/**
 * A.5.2, A.3.4 — une règle de surveillance s'adapte aux normes de l'organisme : version révisée et publiée sans intervention de
 * l'éditeur, qui remplace la précédente ; scénarios : e2e/scenarios/exigences-a-completes.md.
 */
test.describe("A.5.2 / A.3.4 — règle adaptée aux normes de l'organisme", () => {
  test("la version adaptée, publiée par une autre personne, remplace la précédente pour les résultats suivants", async ({ page, request },
    infos) => {
    // Parcours le plus long (catalogues, deux versions, deux sujets, deux ADT et ORU, trois contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const { code, id } = await regleEnVigueur(request, infos.project.name);
    const temoin = await admettreEtTransmettre(request, A52.programme, A52.programme.observation.valeur);
    expect(await casDuPatient(request, A52.tenant, { patient: temoin, definition: id }), "la version en vigueur détecte le cas")
      .toHaveLength(1);
    await adapterALEcran(page, code);
    const effet = await effetSuivant(request, id);
    const approbateur = await ongletApprobateur(page);
    await approbateur.goto("/administration/surveillance");
    await filtrerListe(approbateur, code);
    await approbateur.getByRole("button", { name: `Approuver et publier ${code}` }).click();
    const publication = approbateur.getByRole("dialog");
    await publication.getByLabel("Date d'effet").fill(effet);
    await publication.getByRole("button", { name: "Approuver et publier" }).click();
    await expect(publication).toBeHidden();

    // Act
    const patient = await admettreEtTransmettre(request, A52.programme, A52.programme.observation.valeur);

    // Assert
    expect(await casDuPatient(request, A52.tenant, { patient, definition: id }), "la version adaptée remplace la précédente").toEqual([]);
    const numero = (await versions(request, id)).length;
    await expect(approbateur.getByRole("row").filter({ hasText: code }).getByRole("cell", { name: A52.publiee(numero, effet) }))
      .toBeVisible();
    await verifierConformite(approbateur);
  });
});
