import { expect, test } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { MT11 } from "../src/donnees";

/**
 * MT-11 — aide en ligne : l'aide de l'écran s'ouvre en modale sans quitter l'écran, consignes de l'organisation comprises (règles 1 à 4) ;
 * la page « Aide » indexe les écrans permis (règle 7) ; l'organisation ajoute un complément, lien non sûr refusé sur son champ (CA-5).
 */
test.describe("MT-11 — aide en ligne", () => {
  test("l'aide de l'écran courant présente l'aide de l'éditeur et la consigne de l'organisation", async ({ page }) => {
    // Arrange
    await page.goto("/surveillance/cas");

    // Act
    await page.getByRole("button", { name: `Aide sur l'écran ${MT11.ecranConsigne}` }).click();

    // Assert
    const modale = page.getByRole("dialog", { name: `Aide — ${MT11.ecranConsigne}` });
    await expect(modale.getByText(MT11.consigneDemonstration)).toBeVisible();
    await expect(page).toHaveURL(/\/surveillance\/cas$/);
    await verifierConformite(page);
  });

  test("la page « Aide » retrouve un écran par mot du titre", async ({ page }) => {
    // Arrange
    await page.goto("/aide");
    await page.getByRole("searchbox", { name: "Chercher un écran" }).fill(MT11.recherche);

    // Act
    await page.getByRole("button", { name: "Chercher", exact: true }).click();

    // Assert
    await expect(page.getByRole("button", { name: `Lire l'aide — ${MT11.ecranConsigne}` })).toBeVisible();
    await verifierConformite(page);
  });

  test("l'organisation ajoute un complément après correction du lien refusé (CA-5)", async ({ page }) => {
    // Arrange
    await page.goto("/administration/aides");
    await page.getByRole("button", { name: "Ajouter un complément" }).click();
    const modale = page.getByRole("dialog", { name: "Ajouter un complément" });
    await modale.getByLabel("Écran").selectOption(MT11.ajout.cle);
    await modale.getByLabel("Texte du bloc 1").fill(MT11.ajout.texte);
    await modale.getByRole("group", { name: "Français (requis)" }).getByRole("button", { name: "Ajouter un lien" }).click();
    await modale.getByLabel("Libellé du lien 2").fill(MT11.ajout.libelleLien);
    await modale.getByLabel("Adresse du lien 2").fill(MT11.ajout.lienInvalide);
    await modale.getByRole("button", { name: "Enregistrer le complément" }).click();
    await expect(modale.getByText(MT11.attendus.lienInvalide)).toBeVisible();
    await verifierConformite(page);
    await modale.getByLabel("Adresse du lien 2").fill(MT11.ajout.lienValide);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le complément" }).click();

    // Assert
    await expect(modale).toBeHidden();
    await expect(page.getByRole("rowheader", { name: MT11.ajout.ecran, exact: true })).toBeVisible();
    await verifierConformite(page);
  });
});
