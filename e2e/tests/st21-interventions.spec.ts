import { expect, test, type APIRequestContext } from "../src/session";
import { catalogueFixe, creerPatient, installationFixe, parametrerExpositions, valeurDuCatalogue } from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { ST03BIS, ST21 } from "../src/donnees";

/** Types d'exposition de ST-03 bis désignés (mêmes modes à chaque tir) et installation fixe (Arrange par l'API). */
async function referentiel(request: APIRequestContext): Promise<void> {
  const { tenant } = ST21;
  const types = await catalogueFixe(request, tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
  const ventilateur = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.ventilateur);
  const intervention = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.intervention);
  await parametrerExpositions(request, tenant, { catalogue: types, modes: [{ typeId: ventilateur, mode: "JOURS" },
    { typeId: intervention, mode: "EVENEMENTS" }] });
  await installationFixe(request, tenant, { ...ST21.installation, unites: [] });
}

/**
 * ST-21 (A.1.7.3, A.4.7, A.1.3 ; ADR 0033) — intervention saisie avec son type de chirurgie ; le chirurgien choisi dans le catalogue
 * et le taux d'ISO ventilé par chirurgien relèvent de ST-37 (st37-chirurgien.spec.ts). Scénarios : e2e/scenarios/st21-interventions.md.
 */
test.describe("ST-21 — interventions", () => {
  test("une intervention déclarée dans la fiche conserve son type de chirurgie", async ({ page, request }) => {
    // Arrange
    await referentiel(request);
    const patient = await creerPatient(request, ST21.tenant, ST21.patient);
    await page.goto(`/patients/${patient.id}`);
    await page.getByRole("button", { name: "Déclarer une exposition" }).click();
    const modale = page.getByRole("dialog", { name: "Déclarer une exposition" });
    await modale.getByLabel("Type d'exposition").selectOption({ label: libelleValeur(ST03BIS.intervention) });
    await modale.getByLabel("Installation").selectOption({ label: `${ST21.installation.code} — ${ST21.installation.nom}` });
    await modale.getByLabel("Début").fill(ST21.intervention);
    await modale.getByLabel("Type de chirurgie (code)").fill(ST21.typeChirurgie);
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'exposition" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(page.getByRole("table", { name: "Expositions" }).getByRole("cell", { name: ST21.typeChirurgie, exact: true })).toBeVisible();
    await verifierConformite(page);
  });
});
