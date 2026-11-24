import { expect, test, type APIRequestContext } from "../src/session";
import {
  catalogueFixe, creerIndicateur, creerPatient, declarerCas, declarerIntervention, designerProgrammes, installationFixe,
  parametrerExpositions, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST03BIS, ST21 } from "../src/donnees";

interface Referentiel { readonly installation: string; readonly intervention: string; readonly programme: string }

/** Types d'exposition de ST-03 bis désignés (mêmes modes à chaque tir), programme de ST-02, installation fixe (Arrange par l'API). */
async function referentiel(request: APIRequestContext): Promise<Referentiel> {
  const { tenant } = ST21;
  const types = await catalogueFixe(request, tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
  const ventilateur = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.ventilateur);
  const intervention = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.intervention);
  await parametrerExpositions(request, tenant, { catalogue: types, modes: [{ typeId: ventilateur, mode: "JOURS" },
    { typeId: intervention, mode: "EVENEMENTS" }] });
  const programmes = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, tenant, programmes);
  const installation = await installationFixe(request, tenant, { ...ST21.installation, unites: [] });
  return { installation, intervention, programme };
}

/**
 * ST-21 (A.1.7.3, A.4.7, A.1.3 ; ADR 0033) — interventions saisies avec chirurgien et type de chirurgie, taux d'ISO ventilé par
 * chirurgien ; scénarios : e2e/scenarios/st21-interventions.md.
 */
test.describe("ST-21 — interventions et taux d'ISO ventilés", () => {
  test("une intervention déclarée dans la fiche conserve son chirurgien et son type de chirurgie", async ({ page, request }) => {
    // Arrange
    await referentiel(request);
    const patient = await creerPatient(request, ST21.tenant, ST21.patient);
    const chirurgien = valeurUnique(ST21.chirurgiens.frequent.gabaritCode);
    await page.goto(`/patients/${patient.id}`);
    await page.getByRole("button", { name: "Déclarer une exposition" }).click();
    const modale = page.getByRole("dialog", { name: "Déclarer une exposition" });
    await modale.getByLabel("Type d'exposition").selectOption({ label: libelleValeur(ST03BIS.intervention) });
    await modale.getByLabel("Installation").selectOption({ label: `${ST21.installation.code} — ${ST21.installation.nom}` });
    await modale.getByLabel("Début").fill(ST21.interventions.premiere);
    await modale.getByLabel("Code du chirurgien").fill(chirurgien);
    await modale.getByLabel("Nom du chirurgien").fill(ST21.chirurgiens.frequent.nom);
    await modale.getByLabel("Type de chirurgie (code)").fill(ST21.typeChirurgie);
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'exposition" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(page.getByRole("table", { name: "Expositions" })
      .getByRole("cell", { name: `${ST21.chirurgiens.frequent.nom} (${chirurgien}) · ${ST21.typeChirurgie}` })).toBeVisible();
    await verifierConformite(page);
  });

  test("le taux d'ISO se ventile par chirurgien sur ses interventions", async ({ page, request }) => {
    // Parcours long (référentiel, trois interventions, un cas, calcul, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const ref = await referentiel(request);
    const frequent = valeurUnique(ST21.chirurgiens.frequent.gabaritCode);
    const rare = valeurUnique(ST21.chirurgiens.rare.gabaritCode);
    const intervenir = async (debut: string, code: string, nom: string) => {
      const patient = (await creerPatient(request, ST21.tenant, ST21.patient)).id;
      await declarerIntervention(request, ST21.tenant, patient, { typeId: ref.intervention, installationId: ref.installation, debut,
        chirurgienCode: code, chirurgienNom: nom, typeChirurgie: ST21.typeChirurgie });
      return patient;
    };
    await intervenir(ST21.interventions.premiere, frequent, ST21.chirurgiens.frequent.nom);
    await intervenir(ST21.interventions.seconde, frequent, ST21.chirurgiens.frequent.nom);
    const opere = await intervenir(ST21.interventions.rare, rare, ST21.chirurgiens.rare.nom);
    await declarerCas(request, ST21.tenant, { patientId: opere, programmeId: ref.programme, installationId: ref.installation, debut: ST21.debutCas });
    const code = valeurUnique(ST21.indicateur.gabaritCode);
    await creerIndicateur(request, ST21.tenant, { code, libelles: { "fr-CA": ST21.indicateur.libelle }, formule: { programmeId: ref.programme,
      etats: [], denominateur: "EXPOSITION", typeExpositionId: ref.intervention, multiplicateur: ST21.indicateur.multiplicateur } });
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST21.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST21.installation.code} — ${ST21.installation.nom}` });
    await formulaire.getByLabel("Premier jour").fill(ST21.periode.debut);
    await formulaire.getByLabel("Dernier jour").fill(ST21.periode.fin);
    await formulaire.getByLabel("Ventiler par").selectOption({ label: "Chirurgien" });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: ST21.attendus.tableau });
    await expect(tableau.getByRole("row", { name: new RegExp(`^${ST21.chirurgiens.frequent.nom} \\(${frequent}\\) 0 2 `) })).toBeVisible();
    await expect(tableau.getByRole("row", { name: new RegExp(`^${ST21.chirurgiens.rare.nom} \\(${rare}\\) 1 1 `) })).toBeVisible();
    await verifierConformite(page);
  });
});
