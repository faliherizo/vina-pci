import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { catalogueFixe, creerIndicateur, designerProgrammes, installationFixe, valeurDuCatalogue, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST27 } from "../src/donnees";

/** Programme de ST-02 désigné, puis un indicateur rapporté aux patients-jours (Arrange par l'API) ; rend son code. */
async function indicateur(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, ST27.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST27.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST27.tenant, programmes);
  const code = valeurUnique(ST27.indicateur.gabaritCode);
  await creerIndicateur(request, ST27.tenant, { code, libelles: { "fr-CA": ST27.indicateur.libelle }, formule: { programmeId: programme,
    etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: ST27.indicateur.multiplicateur } });
  return code;
}

/** Exercice de 13 périodes proposé puis enregistré dans la modale du calendrier financier (UI-63) ; rend son nom. */
async function definirExercice(page: Page): Promise<string> {
  const nom = valeurUnique(ST27.exercice.gabaritNom);
  await page.goto("/administration/calendrier-financier");
  await page.getByRole("button", { name: "Définir un exercice" }).click();
  const modale = page.getByRole("dialog", { name: "Définir un exercice" });
  await modale.getByLabel("Méthode de découpage").selectOption({ label: ST27.exercice.strategie });
  await modale.getByLabel("Premier jour de l'exercice").fill(ST27.exercice.premierJour);
  await modale.getByRole("button", { name: "Proposer les périodes" }).click();
  // Enregistrer avant que la proposition ne remplisse les bornes enverrait des périodes vides (400 « début requis »).
  await expect(modale.getByLabel("Début de la période 1", { exact: true })).not.toHaveValue("");
  await modale.getByLabel(/Nom de l'exercice/).fill(nom);
  await modale.getByRole("button", { name: "Enregistrer l'exercice" }).click();
  await expect(modale).toBeHidden();
  return nom;
}

/** Formulaire du taux rempli jusqu'au croisement coché, pour l'axe donné. */
async function croiser(page: Page, preparation: { readonly code: string; readonly exercice: string }, axe: string): Promise<void> {
  await page.goto("/analytique/rapports");
  const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
  await formulaire.getByLabel("Indicateur").selectOption({ label: `${preparation.code} — ${ST27.indicateur.libelle}` });
  await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST27.installation.code} — ${ST27.installation.nom}` });
  await formulaire.getByLabel("Ventiler par").selectOption({ label: axe });
  await formulaire.getByLabel("Exercice financier (ventilation par période)").selectOption({ label: preparation.exercice });
  await formulaire.getByLabel("Croiser avec les périodes financières de l'exercice").check();
  await formulaire.getByRole("button", { name: "Calculer" }).click();
}

/** Installation, indicateur et exercice du tenant (Arrange) ; rend le code de l'indicateur et le nom de l'exercice. */
async function preparer(page: Page, request: APIRequestContext): Promise<{ readonly code: string; readonly exercice: string }> {
  await installationFixe(request, ST27.tenant, { ...ST27.installation, unites: [] });
  const code = await indicateur(request);
  return { code, exercice: await definirExercice(page) };
}

test.describe("ST-27 — taux ventilé croisé avec les périodes financières (A.7.5, B.2.6)", () => {
  test("la spécialité se croise avec chaque période, dans une région défilable sans déborder la page (CA-1, CA-3)", async ({ page,
    request }) => {
    // Parcours long (préparation, calcul de 14 ventilations, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const preparation = await preparer(page, request);

    // Act
    await croiser(page, preparation, ST27.axe);

    // Assert
    const tableau = page.getByRole("table", { name: new RegExp(ST27.attendus.tableau) });
    await expect(tableau.getByRole("columnheader", { name: ST27.attendus.colonneExercice, exact: true })).toBeVisible();
    await expect(tableau.getByRole("columnheader", { name: ST27.attendus.colonnePremiere, exact: true })).toBeAttached();
    await expect(tableau.getByRole("columnheader", { name: ST27.attendus.colonneDerniere, exact: true })).toBeAttached();
    await expect(tableau.getByRole("rowheader", { name: ST27.attendus.piedDeTableau })).toBeVisible();
    await expect(tableau.getByText(ST27.attendus.aucuneValeur)).toBeVisible();
    await expect(page.getByRole("region", { name: new RegExp(ST27.attendus.tableau) })).toHaveAttribute("tabindex", "0");
    await verifierConformite(page);
  });

  test("la période financière ne se croise pas avec elle-même (CA-2)", async ({ page, request }) => {
    // Parcours long (préparation par la modale du calendrier) : délai triplé.
    test.slow();

    // Arrange
    const preparation = await preparer(page, request);

    // Act
    await croiser(page, preparation, "Période financière");

    // Assert
    await expect(page.getByText(new RegExp(ST27.attendus.refusPeriode)).first()).toBeVisible();
    await verifierConformite(page);
  });
});
