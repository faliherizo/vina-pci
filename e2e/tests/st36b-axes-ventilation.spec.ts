import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { catalogueFixe, creerIndicateur, designerProgrammes, installationFixe, valeurDuCatalogue, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { filtrerListe } from "../src/listes";
import { ST02, ST03, ST16B, ST36B } from "../src/donnees";

/** Programme de ST-02 désigné, puis un indicateur rapporté aux patients-jours (Arrange par l'API) ; rend son code. */
async function indicateur(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, ST36B.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST36B.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST36B.tenant, programmes);
  const code = valeurUnique(ST16B.indicateur.gabaritCode);
  await creerIndicateur(request, ST36B.tenant, { code, libelles: { "fr-CA": ST16B.indicateur.libelle }, formule: { programmeId: programme,
    etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: ST16B.indicateur.multiplicateur } });
  return code;
}

/** Taux de l'indicateur pour l'installation des axes, ventilé par l'axe choisi (libellé affiché). */
async function ventiler(page: Page, code: string, axe: string): Promise<void> {
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
  await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST16B.indicateur.libelle}` });
  await formulaire.getByLabel("Installation").selectOption({ label: `${ST36B.installation.code} — ${ST36B.installation.nom}` });
  await formulaire.getByLabel("Premier jour").fill("2026-03-01");
  await formulaire.getByLabel("Dernier jour").fill("2026-03-31");
  await formulaire.getByLabel("Ventiler par").selectOption({ label: axe });
  await formulaire.getByRole("button", { name: "Calculer" }).click();
}

test.describe("ST-36 b — ventilation par unité, clientèle et tranche d'âge", () => {
  test.beforeEach(async ({ request }) => {
    await installationFixe(request, ST36B.tenant, { code: ST36B.installation.code, nom: ST36B.installation.nom,
      unites: [ST36B.installation.unite] });
  });

  test("les tranches d'âge se définissent dans une modale, puis ventilent le taux (R-7, R-12)", async ({ page, request }) => {
    // Arrange
    const code = await indicateur(request);
    await page.goto("/administration/indicateurs");
    await page.getByRole("button", { name: "Tranches d'âge" }).click();
    const modale = page.getByRole("dialog", { name: "Tranches d'âge de votre organisation" });
    await modale.getByLabel("Âges de début des tranches").fill(ST36B.tranches);
    await verifierConformite(page);
    await modale.getByRole("button", { name: "Enregistrer les tranches d'âge" }).click();
    await expect(modale).toBeHidden();

    // Act
    await ventiler(page, code, "Tranche d'âge");

    // Assert
    await expect(page.getByRole("table", { name: ST36B.attendus.tableauTranche })).toBeVisible();
    await verifierConformite(page);
  });

  test("la clientèle d'une unité s'attribue depuis ses unités, puis ventile le taux (R-4, R-12)", async ({ page, request }) => {
    // Arrange
    const code = await indicateur(request);
    const catalogue = await catalogueFixe(request, ST36B.tenant, ST36B.clienteles.catalogue.code, ST36B.clienteles.catalogue.libelle);
    await valeurDuCatalogue({ api: request, tenant: ST36B.tenant, catalogue }, ST36B.clienteles.valeur);
    await page.goto("/administration/installations");
    await page.getByRole("button", { name: "Paramètres" }).click();
    const parametres = page.getByRole("dialog");
    await parametres.getByLabel("Catalogue des clientèles des unités")
      .selectOption({ label: `${ST36B.clienteles.catalogue.code} — ${ST36B.clienteles.catalogue.libelle}` });
    await parametres.getByRole("button", { name: "Enregistrer le catalogue des clientèles" }).click();
    await expect(parametres).toBeHidden();
    await filtrerListe(page, ST36B.installation.code);
    await page.getByRole("button", { name: `Unités de ${ST36B.installation.code}` }).click();
    const unites = page.getByRole("dialog");
    const unite = ST36B.installation.unite.code;
    await unites.getByRole("combobox", { name: `Clientèle de l'unité ${unite}` })
      .selectOption({ label: `${ST36B.clienteles.valeur.code} — ${ST36B.clienteles.valeur.libelle}` });
    await unites.getByRole("button", { name: `Enregistrer la clientèle de l'unité ${unite}` }).click();
    await expect(unites.getByRole("status")).toHaveText(ST36B.attendus.clienteleEnregistree);
    await verifierConformite(page);

    // Act
    await ventiler(page, code, "Clientèle");

    // Assert
    await expect(page.getByRole("table", { name: ST36B.attendus.tableauClientele })).toBeVisible();
    await verifierConformite(page);
  });

  test("le taux se ventile par unité de soins de l'installation (R-1, R-12)", async ({ page, request }) => {
    // Arrange
    const code = await indicateur(request);

    // Act
    await ventiler(page, code, "Unité de soins");

    // Assert
    await expect(page.getByRole("table", { name: ST36B.attendus.tableauUnite })).toBeVisible();
    await verifierConformite(page);
  });
});
