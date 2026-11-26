import { expect, test } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { EF008 } from "../src/donnees";
import { envoyerDemande, preparerCibles, programmeFixe } from "../src/refus";

/**
 * EF-008, EF-009, EF-018 — rapports, extractions et journal : paramètre manquant ou période invalide refusés par champ (400), droit
 * refusé (403) ; le refus d'une extraction s'explique sous son champ ; scénarios : e2e/scenarios/refus-par-exigence.md.
 */
test.describe("EF-008, EF-009, EF-018 — rapports et extractions : refus et limites", () => {
  for (const refus of EF008.refus) {
    test(`${refus.exigence} — ${refus.action} → ${String(refus.statut)}`, async ({ request }) => {
      // Arrange
      const cibles = await preparerCibles(refus, { programme: () => programmeFixe(request, EF008.organisations.proprietaire) });

      // Act
      const reponse = await envoyerDemande(request, EF008.organisations, { refus, cibles });

      // Assert
      expect(reponse.status()).toBe(refus.statut);
      expect(await reponse.json()).toMatchObject(refus.attendu);
    });
  }

  test("EF-009 — une extraction sans programme est expliquée sous le champ, sans fichier remis", async ({ page }) => {
    // Arrange
    await page.goto("/analytique/exports");
    const formulaire = page.getByRole("form", { name: "Préparer une extraction" });

    // Act
    await formulaire.getByRole("button", { name: "Exporter" }).click();

    // Assert
    await expect(formulaire.getByText(EF008.ecran.programmeRequis)).toBeVisible();
    await expect(formulaire.getByLabel("Programme de surveillance")).toHaveAttribute("aria-invalid", "true");
    await expect(page.getByRole("status")).toHaveCount(0);
    await verifierConformite(page);
  });
});
