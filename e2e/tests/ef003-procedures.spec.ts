// Annexe 7.00, critères prouvés ici : A.1.2.3, A.1.4, A.1.7.3 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type Page } from "../src/session";
import { catalogueFixe, creerPatientAuNam, installationFixe, nomUnique, valeurDuCatalogue, valeurUnique } from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { EF003, ST03BIS } from "../src/donnees";

/** Catalogue des types d'exposition partagé avec ST-03 bis, désigné dans l'interface (idempotent). */
async function designerCatalogue(page: Page): Promise<void> {
  await page.goto("/administration/expositions");
  await page.getByRole("button", { name: "Modifier le catalogue", exact: true }).click();
  await page.getByRole("dialog").getByLabel("Catalogue des types d'exposition").selectOption({ label: libelleValeur(ST03BIS.catalogue) });
  await page.getByRole("dialog").getByRole("button", { name: "Enregistrer le catalogue" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/**
 * EF-003 — infections associées aux procédures de soins (PAV, bactériémie sur cathéter d'hémodialyse, infection urinaire sur sonde,
 * ISO) : chaque procédure est un type d'exposition du tenant, déclaré dans la fiche du patient ; il alimente ensuite les
 * dénominateurs (prouvé par ST-03 bis pour la ventilation).
 */
test.describe("EF-003 — procédures de soins à risque", () => {
  for (const procedure of EF003.procedures) {
    test(`une exposition « ${procedure.libelle} » (${procedure.infection}) se déclare dans la fiche du patient`, async ({ page, request }) => {
      test.slow();
      // Arrange
      const tenant = EF003.tenant;
      const catalogue = await catalogueFixe(request, tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
      await valeurDuCatalogue({ api: request, tenant, catalogue }, procedure);
      await designerCatalogue(page);
      await installationFixe(request, tenant, { ...EF003.installation, unites: [] });
      const patient = await creerPatientAuNam(request, tenant, { nom: nomUnique(EF003.patient.nom), prenom: EF003.patient.prenom,
        dateNaissance: EF003.patient.dateNaissance, nam: valeurUnique(EF003.patient.gabaritNam) });
      await page.goto(`/patients/${patient}`);
      const section = page.getByRole("region", { name: "Expositions" });
      await section.getByRole("button", { name: "Déclarer une exposition" }).click();
      const declaration = page.getByRole("dialog");
      await declaration.getByLabel("Type d'exposition").selectOption({ label: libelleValeur(procedure) });
      await declaration.getByLabel("Installation", { exact: true }).selectOption({ label: libelleValeur({ code: EF003.installation.code,
        libelle: EF003.installation.nom }) });
      await declaration.getByLabel("Début").fill(EF003.debut);
      await verifierConformite(page);

      // Act
      await declaration.getByRole("button", { name: "Enregistrer l'exposition" }).click();

      // Assert
      await expect(page.getByRole("dialog")).toBeHidden();
      await expect(section.getByRole("button", { name: `Retirer l'exposition ${libelleValeur(procedure)}` })).toBeVisible();
      await verifierConformite(page);
    });
  }
});
