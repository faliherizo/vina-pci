import { expect, test, type Page } from "../src/session";
import { ADRESSE_API, jetonOperateur, jetonPlateforme, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST65 } from "../src/donnees";

/** Session de l'opératrice substituée au démarrage de l'onglet (session de développement, MT-01 bis règle 6). */
async function operatrice(page: Page): Promise<void> {
  await page.addInitScript((jeton) => { sessionStorage.setItem("pci.jeton-developpement", jeton); },
    jetonOperateur(ST65.operateur.sujet, ST65.operateur.permissions));
}

test.describe("ST-65 — console de la plateforme : vue d'ensemble, modules, registre filtrable", () => {
  test("l'accueil de l'opératrice est la vue d'ensemble : indicateurs et adoption des modules (CA-4, CA-7)", async ({ page }) => {
    // Arrange
    await operatrice(page);

    // Act
    await page.goto("/");

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST65.attendus.accueil })).toBeVisible();
    await expect(page.getByRole("list", { name: ST65.attendus.indicateurs })).toBeVisible();
    await expect(page.getByRole("table", { name: ST65.attendus.adoption })).toBeVisible();
    await verifierConformite(page);
  });

  test("la page des modules présente le catalogue par famille (CA-5, CA-7)", async ({ page }) => {
    // Arrange
    await operatrice(page);

    // Act
    await page.goto("/plateforme/modules");

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST65.attendus.pageModules })).toBeVisible();
    await expect(page.getByRole("link", { name: ST65.module.libelle, exact: true })).toBeVisible();
    await verifierConformite(page);
  });

  test("un module choisi montre ses tenants, et la bascule s'annonce en modale sans rien changer avant confirmation (CA-5, CA-7)", async ({ page }) => {
    // Arrange
    await operatrice(page);
    await page.goto(`/plateforme/modules?module=${ST65.module.code}`);
    const tableau = page.getByRole("table", { name: ST65.attendus.tableauModule });

    // Act
    await tableau.getByRole("button").first().click();

    // Assert
    await expect(page.getByRole("dialog")).toContainText(ST65.module.libelle);
    await verifierConformite(page);
  });

  test("le registre se filtre côté serveur sur le code du tenant (CA-2, CA-6)", async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(ST65.locataire.gabaritCode);
    await request.post(`${ADRESSE_API}/api/v1/plateforme/locataires`, {
      headers: { Authorization: `Bearer ${jetonPlateforme()}` },
      data: { code, nom: ST65.locataire.nom, languesActives: ST65.locataire.languesActives, fuseauHoraire: ST65.locataire.fuseauHoraire,
        administrateurInitial: ST65.locataire.administrateurInitial } });
    await operatrice(page);
    await page.goto("/plateforme/locataires");
    const filtres = page.getByRole("search", { name: ST65.attendus.filtrer });
    await filtres.getByLabel(ST65.attendus.recherche).fill(code.toUpperCase());

    // Act
    await filtres.getByRole("button", { name: ST65.attendus.boutonFiltrer }).click();

    // Assert
    const registre = page.getByRole("table", { name: ST65.attendus.registre });
    await expect(registre.getByRole("link", { name: code })).toBeVisible();
    await expect(registre.getByRole("row")).toHaveCount(2);
    await verifierConformite(page);
  });
});
