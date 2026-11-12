import { expect, test } from "@playwright/test";
import { verifierConformite } from "../src/conformite";
import { MT08B } from "../src/donnees";

/**
 * MT-08 b — durées de conservation fixées dans l'interface (règle 1) ; durée hors bornes refusée sur son champ (CA-4). La durée
 * enregistrée est la même à chaque largeur : le scénario converge. La destruction elle-même est prouvée en intégration.
 */
test.describe("MT-08 b — rétention par catégorie", () => {
  test("une durée hors bornes est refusée sur son champ, une durée valide est enregistrée (CA-4)", async ({ page }) => {
    // Arrange
    await page.goto("/administration/retention");
    const notifications = page.getByLabel(MT08B.libelles.NOTIFICATIONS);
    const consultations = page.getByLabel(MT08B.libelles.CONSULTATIONS_SENSIBLES);
    await consultations.fill(MT08B.horsBornesConsultations);
    await page.getByRole("button", { name: "Enregistrer les durées" }).click();
    await expect(page.getByText(MT08B.attendus.horsBornes)).toBeVisible();
    await expect(consultations).toHaveAttribute("aria-invalid", "true");
    await verifierConformite(page);
    await consultations.fill("");
    await notifications.fill(MT08B.duree);

    // Act
    await page.getByRole("button", { name: "Enregistrer les durées" }).click();

    // Assert
    await expect(page.getByRole("status").filter({ hasText: MT08B.attendus.enregistrees })).toBeVisible();
    await page.reload();
    await expect(page.getByLabel(MT08B.libelles.NOTIFICATIONS)).toHaveValue(MT08B.duree);
    await verifierConformite(page);
  });
});
