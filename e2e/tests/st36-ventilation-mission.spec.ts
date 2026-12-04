import { expect, test } from "../src/session";
import { catalogueFixe, creerIndicateur, designerProgrammes, valeurDuCatalogue, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST16B } from "../src/donnees";

test.describe("ST-36 — ventilation par mission de l'installation", () => {
  test("sans installation, le taux est ventilé par mission sur toute la portée, sans export (R-4, R-9)", async ({ page, request }) => {
    // Arrange
    const programmes = await catalogueFixe(request, ST16B.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
    const programme = await valeurDuCatalogue({ api: request, tenant: ST16B.tenant, catalogue: programmes }, ST02.programme);
    await designerProgrammes(request, ST16B.tenant, programmes);
    const code = valeurUnique(ST16B.indicateur.gabaritCode);
    await creerIndicateur(request, ST16B.tenant, { code, libelles: { "fr-CA": ST16B.indicateur.libelle }, formule: { programmeId: programme,
      etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: ST16B.indicateur.multiplicateur } });
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST16B.indicateur.libelle}` });
    await formulaire.getByLabel("Premier jour").fill("2026-03-01");
    await formulaire.getByLabel("Dernier jour").fill("2026-03-31");
    await formulaire.getByLabel("Ventiler par").selectOption({ label: "Mission de l'installation" });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    await expect(page.getByRole("table", { name: "Taux par Mission de l'installation" })).toBeVisible();
    const global = page.getByRole("region", { name: `${code} — ${ST16B.indicateur.libelle}` });
    await expect(global.getByText("Toute ma portée")).toBeVisible();
    await expect(global.getByRole("button", { name: /Exporter/u })).toHaveCount(0);
    await verifierConformite(page);
  });
});
