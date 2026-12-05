import { expect, test } from "../src/session";
import { verifierConformite } from "../src/conformite";

/** ST-31 (UI-85) : la confirmation d'import du jeu de référence est conforme, et la fermer n'importe rien. */
test.describe("ST-31 — jeu de définitions de référence", () => {
  test("la modale d'import est conforme et se ferme sans rien importer", async ({ page }) => {
    // Arrange
    await page.goto("/administration/surveillance");
    const importer = page.getByRole("button", { name: /^Importer \d+ définitions? en brouillons?$/ });
    await importer.click();
    const modale = page.getByRole("dialog", { name: "Importer le jeu de référence" });
    await expect(modale.getByRole("button", { name: "Confirmer l'import" })).toBeVisible();
    await verifierConformite(page);

    // Act
    await page.keyboard.press("Escape");

    // Assert
    await expect(modale).toBeHidden();
    await expect(importer).toBeFocused();
  });
});
