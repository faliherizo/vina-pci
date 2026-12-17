import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { ADRESSE_API, jeton, nomUnique, valeurUnique } from "../src/api";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { ST69 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.12, B.8.8

const ACCES = `${ADRESSE_API}/api/v1/acces`;

/** Rôle créé par l'API pour l'essai : nom unique, une permission. */
async function creerRole(api: APIRequestContext): Promise<{ readonly id: string; readonly nom: string }> {
  const nom = nomUnique(ST69.role.gabaritNom);
  const reponse = await api.post(`${ACCES}/roles`, { headers: { Authorization: `Bearer ${jeton(ST69.tenant)}` },
    data: { code: valeurUnique(ST69.role.gabaritCode), nom, permissions: [ST69.role.permissionInitiale] } });
  expect(reponse.status()).toBe(201);
  return { id: ((await reponse.json()) as { id: string }).id, nom };
}

/** Attribue le rôle à un utilisateur inscrit pour l'essai. */
async function attribuer(api: APIRequestContext, role: string): Promise<void> {
  const entetes = { Authorization: `Bearer ${jeton(ST69.tenant)}` };
  const inscription = await api.post(`${ACCES}/utilisateurs`, { headers: entetes,
    data: { sujet: valeurUnique(ST69.utilisateur.gabaritSujet), nomAffiche: ST69.utilisateur.nomAffiche } });
  const utilisateur = ((await inscription.json()) as { id: string }).id;
  const attribution = await api.post(`${ACCES}/utilisateurs/${utilisateur}/attributions`, { headers: entetes, data: { roleId: role } });
  expect(attribution.status()).toBe(201);
}

/** Page des accès, liste des rôles restreinte au rôle de l'essai. */
async function ouvrirAcces(page: Page, nom: string): Promise<void> {
  await page.goto("/administration/acces");
  await filtrerListe(page, nom, "Rôles");
}

/** ST-69 — droits par fonctionnalité, redéfinition et retrait d'un rôle (ADR 0062). */
test.describe("ST-69 — gestion des rôles", () => {
  test("chaque permission proposée porte un libellé en clair, regroupée par fonctionnalité (CA-1)", async ({ page }) => {
    // Arrange
    await page.goto("/administration/acces");

    // Act
    await page.getByRole("button", { name: "Nouveau rôle" }).click();

    // Assert
    const modale = page.getByRole("dialog");
    await expect(modale.getByRole("group", { name: ST69.attendus.fonctionnalitePatients })).toBeVisible();
    const sansLibelle = await modale.locator(".choix-permissions .case").evaluateAll((cases) => cases
      .filter((element) => element.textContent.trim() === element.querySelector("input")?.value)
      .map((element) => element.querySelector("input")?.value));
    expect(sansLibelle).toEqual([]);
    await verifierConformite(page);
  });

  test("redéfinit le nom et les permissions d'un rôle (CA-2)", async ({ page, request }) => {
    // Arrange
    const role = await creerRole(request);
    const nouveauNom = nomUnique(ST69.role.gabaritNom);
    await ouvrirAcces(page, role.nom);
    await page.getByRole("button", { name: `Modifier le rôle ${role.nom}`, exact: true }).click();
    const modale = page.getByRole("dialog");
    await expect(modale.getByRole("checkbox", { name: ST69.role.libellePermissionInitiale })).toBeChecked();
    await modale.getByLabel("Nom", { exact: true }).fill(nouveauNom);
    await modale.getByRole("checkbox", { name: ST69.role.libellePermissionAjoutee }).check();
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer les modifications" }).click();

    // Assert
    await expect(modale).toBeHidden();
    await filtrerListe(page, nouveauNom, "Rôles");
    const carte = page.getByRole("listitem").filter({ hasText: nouveauNom });
    await expect(carte).toContainText(ST69.attendus.etendueApresModification);
    await verifierConformite(page);
  });

  test("retire un rôle que personne ne détient, après confirmation (CA-4)", async ({ page, request }) => {
    // Arrange
    const role = await creerRole(request);
    await ouvrirAcces(page, role.nom);
    await page.getByRole("button", { name: `Retirer le rôle ${role.nom}`, exact: true }).click();
    await verifierConformite(page);

    // Act
    await page.getByRole("dialog").getByRole("button", { name: "Retirer le rôle", exact: true }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(page.getByRole("button", { name: `Modifier le rôle ${role.nom}`, exact: true })).toHaveCount(0);
  });

  test("refuse de retirer un rôle encore attribué et l'explique (CA-4)", async ({ page, request }) => {
    // Arrange
    const role = await creerRole(request);
    await attribuer(request, role.id);
    await ouvrirAcces(page, role.nom);
    await page.getByRole("button", { name: `Retirer le rôle ${role.nom}`, exact: true }).click();

    // Act
    await page.getByRole("dialog").getByRole("button", { name: "Retirer le rôle", exact: true }).click();

    // Assert
    await expect(page.getByRole("dialog").getByRole("alert")).toContainText(ST69.attendus.encoreAttribue);
    await verifierConformite(page);
  });
});
