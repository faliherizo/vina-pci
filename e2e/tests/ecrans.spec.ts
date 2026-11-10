import { expect, test } from "@playwright/test";
import { verifierConformite } from "../src/conformite";
import { ECRANS } from "../src/donnees";

/** Tout écran ajouté à donnees/ecrans.json est contrôlé ici, à chaque largeur de référence. */
for (const ecran of ECRANS) {
  test(`${ecran.nom} : accessible, sans débordement, cibles ≥ 44 px`, async ({ page }) => {
    // Arrange
    await page.goto(ecran.chemin);

    // Act
    const titre = page.getByRole("heading", { level: 1, name: ecran.titre });

    // Assert
    await expect(titre).toBeVisible();
    await verifierConformite(page);
  });
}
