// Annexe 7.00, critères prouvés ici : A.1.5, A.1.8 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import { catalogueFixe, creerIndicateur, designerProgrammes, installationFixe, valeurDuCatalogue, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { filtrerListe } from "../src/listes";
import { ST02, ST03, ST16B } from "../src/donnees";

/** Programme de ST-02 désigné, puis un indicateur rapporté aux patients-jours (Arrange par l'API) ; rend son code. */
async function indicateur(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, ST16B.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST16B.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST16B.tenant, programmes);
  const code = valeurUnique(ST16B.indicateur.gabaritCode);
  await creerIndicateur(request, ST16B.tenant, { code, libelles: { "fr-CA": ST16B.indicateur.libelle }, formule: { programmeId: programme,
    etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: ST16B.indicateur.multiplicateur } });
  return code;
}

/** Exercice proposé en 13 périodes de 4 semaines puis enregistré dans la modale (UI-63) ; rend son nom. */
async function definirExercice(page: Page): Promise<string> {
  const nom = valeurUnique(ST16B.exercice.gabaritNom);
  await page.goto("/administration/calendrier-financier");
  await page.getByRole("button", { name: "Définir un exercice" }).click();
  const modale = page.getByRole("dialog", { name: "Définir un exercice" });
  await modale.getByLabel("Méthode de découpage").selectOption({ label: ST16B.exercice.strategie });
  await modale.getByLabel("Premier jour de l'exercice").fill(ST16B.exercice.premierJour);
  await modale.getByRole("button", { name: "Proposer les périodes" }).click();
  await expect(modale.getByLabel("Fin de la période 13")).toHaveValue("2027-03-31");
  await modale.getByLabel(/Nom de l'exercice/).fill(nom);
  await verifierConformite(page);
  await modale.getByRole("button", { name: "Enregistrer l'exercice" }).click();
  await expect(modale).toBeHidden();
  return nom;
}

/** Installation, indicateur et exercice de 13 périodes (Arrange), puis formulaire du taux rempli pour l'axe « Période financière ». */
async function preparerVentilationParPeriode(page: Page, request: APIRequestContext): Promise<Locator> {
  await installationFixe(request, ST16B.tenant, { ...ST16B.installation, unites: [] });
  const code = await indicateur(request);
  const exercice = await definirExercice(page);
  await filtrerListe(page, exercice);
  await expect(page.getByRole("row", { name: new RegExp(exercice) })).toContainText(ST16B.attendus.bornes);
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
  await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST16B.indicateur.libelle}` });
  await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST16B.installation.code} — ${ST16B.installation.nom}` });
  await formulaire.getByLabel("Ventiler par").selectOption({ label: "Période financière" });
  await formulaire.getByLabel("Exercice financier (ventilation par période)").selectOption({ label: exercice });
  return formulaire;
}

test.describe("ST-16 b — taux ventilés et calendrier financier", () => {
  test("un exercice proposé en 13 périodes ventile le taux par période financière, dix périodes par page (CA-7, ST-58)", async ({ page,
    request }) => {
    // Parcours long (préparation, modale, calcul, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const formulaire = await preparerVentilationParPeriode(page, request);

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: "Taux par Période financière" });
    await expect(tableau.getByRole("rowheader")).toHaveCount(10);
    await expect(tableau.getByRole("rowheader", { name: ST16B.attendus.periodeUne })).toBeVisible();
    await expect(page.getByRole("button", { name: "Page suivante" })).toBeEnabled();
    await verifierConformite(page);
  });

  test("la treizième période financière est sur la seconde page, conforme une fois paginée (CA-7, ST-58)", async ({ page, request }) => {
    // Parcours long (préparation, modale, calcul, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const formulaire = await preparerVentilationParPeriode(page, request);
    await formulaire.getByRole("button", { name: "Calculer" }).click();
    const tableau = page.getByRole("table", { name: "Taux par Période financière" });
    await expect(tableau.getByRole("rowheader")).toHaveCount(10);

    // Act
    await page.getByRole("button", { name: "Page suivante" }).click();

    // Assert
    await expect(tableau.getByRole("rowheader")).toHaveCount(3);
    await expect(tableau.getByRole("rowheader", { name: ST16B.attendus.periodeTreize })).toBeVisible();
    await verifierConformite(page);
  });

  test("des périodes non contiguës sont refusées sur la première période fautive (CA-8)", async ({ page }) => {
    // Arrange
    await page.goto("/administration/calendrier-financier");
    await page.getByRole("button", { name: "Définir un exercice" }).click();
    const modale = page.getByRole("dialog", { name: "Définir un exercice" });
    await modale.getByLabel(/Nom de l'exercice/).fill(valeurUnique(ST16B.exercice.gabaritNom));
    await modale.getByRole("button", { name: "Ajouter une période" }).click();
    const [premiere, seconde] = ST16B.exercice.periodesNonContigues;
    await modale.getByLabel("Début de la période 1").fill(premiere?.debut ?? "");
    await modale.getByLabel("Fin de la période 1").fill(premiere?.fin ?? "");
    await modale.getByLabel("Début de la période 2").fill(seconde?.debut ?? "");
    await modale.getByLabel("Fin de la période 2").fill(seconde?.fin ?? "");

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'exercice" }).click();

    // Assert
    await expect(modale.getByLabel("Début de la période 2")).toHaveAttribute("aria-invalid", "true");
    await expect(modale.getByText(new RegExp(ST16B.attendus.contiguite)).first()).toBeVisible();
    await verifierConformite(page);
  });
});
