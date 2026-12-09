import { expect, test, type APIRequestContext } from "../src/session";
import {
  catalogueFixe, creerIndicateur, creerPatient, creerValeur, declarerCas, declarerIntervention, designerChirurgiens, designerProgrammes,
  installationFixe, parametrerExpositions, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { allerJusqua } from "../src/listes";
import { ST02, ST03, ST03BIS, ST37 } from "../src/donnees";

interface Referentiel { readonly installation: string; readonly intervention: string; readonly programme: string; readonly chirurgiens: string }

/**
 * Types d'exposition de ST-03 bis (mêmes modes à chaque tir), programme de ST-02, installation et catalogue des chirurgiens fixes
 * (Arrange par l'API). Le catalogue n'est pas désigné ici : chaque test le désigne lui-même.
 */
async function referentiel(request: APIRequestContext): Promise<Referentiel> {
  const { tenant } = ST37;
  const types = await catalogueFixe(request, tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
  const ventilateur = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.ventilateur);
  const intervention = await valeurDuCatalogue({ api: request, tenant, catalogue: types }, ST03BIS.intervention);
  await parametrerExpositions(request, tenant, { catalogue: types, modes: [{ typeId: ventilateur, mode: "JOURS" },
    { typeId: intervention, mode: "EVENEMENTS" }] });
  const programmes = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, tenant, programmes);
  const installation = await installationFixe(request, tenant, { ...ST37.installation, unites: [] });
  const chirurgiens = await catalogueFixe(request, tenant, ST37.catalogue.code, ST37.catalogue.libelle);
  return { installation, intervention, programme, chirurgiens };
}

/** Chirurgien unique au tir, ajouté au catalogue désigné : son code et son identifiant. */
async function chirurgien(request: APIRequestContext, catalogue: string, modele: { readonly gabaritCode: string; readonly nom: string }) {
  const code = valeurUnique(modele.gabaritCode);
  const id = await creerValeur({ api: request, tenant: ST37.tenant, catalogue }, code, modele.nom);
  return { code, id };
}

/**
 * ST-37 (C-71 / Q-79 ; A.1.7.3, A.4.7 ; ADR 0046) — chirurgien choisi dans le catalogue des chirurgiens désigné par le tenant, nommé
 * par sa valeur du référentiel ; taux d'ISO ventilé par chirurgien. Scénarios : e2e/scenarios/st37-chirurgien.md.
 */
test.describe("ST-37 — chirurgien désigné par le référentiel", () => {
  test("l'administratrice désigne le catalogue des chirurgiens dans les paramètres des expositions", async ({ page, request }) => {
    // Arrange
    await referentiel(request);
    await page.goto("/administration/expositions");
    await expect(page.getByRole("heading", { level: 1, name: ST37.attendus.parametres })).toBeVisible();
    await page.getByRole("button", { name: "Modifier le catalogue des chirurgiens" }).click();
    const modale = page.getByRole("dialog", { name: "Catalogue des chirurgiens" });
    await modale.getByLabel("Catalogue des chirurgiens").selectOption({ label: libelleValeur(ST37.catalogue) });
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le catalogue des chirurgiens" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(page.getByRole("definition").filter({ hasText: libelleValeur(ST37.catalogue) })).toBeVisible();
    await verifierConformite(page);
  });

  test("une intervention déclarée dans la fiche nomme son chirurgien par sa valeur du catalogue", async ({ page, request }) => {
    // Arrange
    const ref = await referentiel(request);
    await designerChirurgiens(request, ST37.tenant, ref.chirurgiens);
    const roy = await chirurgien(request, ref.chirurgiens, ST37.chirurgiens.frequent);
    const patient = await creerPatient(request, ST37.tenant, ST37.patient);
    await page.goto(`/patients/${patient.id}`);
    await page.getByRole("button", { name: "Déclarer une exposition" }).click();
    const modale = page.getByRole("dialog", { name: "Déclarer une exposition" });
    await modale.getByLabel("Type d'exposition").selectOption({ label: libelleValeur(ST03BIS.intervention) });
    await modale.getByLabel("Installation").selectOption({ label: `${ST37.installation.code} — ${ST37.installation.nom}` });
    await modale.getByLabel("Début").fill(ST37.interventions.premiere);
    await modale.getByLabel("Chirurgien", { exact: true }).selectOption({ label: `${ST37.chirurgiens.frequent.nom} (${roy.code})` });
    await modale.getByLabel("Type de chirurgie (code)").fill(ST37.typeChirurgie);
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'exposition" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(page.getByRole("table", { name: "Expositions" })
      .getByRole("cell", { name: `${ST37.chirurgiens.frequent.nom} (${roy.code}) · ${ST37.typeChirurgie}` })).toBeVisible();
    await verifierConformite(page);
  });

  test("le taux d'ISO se ventile par chirurgien nommé", async ({ page, request }) => {
    // Parcours long (référentiel, trois interventions, un cas, calcul, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const ref = await referentiel(request);
    await designerChirurgiens(request, ST37.tenant, ref.chirurgiens);
    const frequent = await chirurgien(request, ref.chirurgiens, ST37.chirurgiens.frequent);
    const rare = await chirurgien(request, ref.chirurgiens, ST37.chirurgiens.rare);
    const intervenir = async (debut: string, chirurgienId: string) => {
      const patient = (await creerPatient(request, ST37.tenant, ST37.patient)).id;
      await declarerIntervention(request, ST37.tenant, patient, { typeId: ref.intervention, installationId: ref.installation, debut,
        chirurgienId, typeChirurgie: ST37.typeChirurgie });
      return patient;
    };
    await intervenir(ST37.interventions.premiere, frequent.id);
    await intervenir(ST37.interventions.seconde, frequent.id);
    const opere = await intervenir(ST37.interventions.rare, rare.id);
    await declarerCas(request, ST37.tenant, { patientId: opere, programmeId: ref.programme, installationId: ref.installation, debut: ST37.debutCas });
    const code = valeurUnique(ST37.indicateur.gabaritCode);
    await creerIndicateur(request, ST37.tenant, { code, libelles: { "fr-CA": ST37.indicateur.libelle }, formule: { programmeId: ref.programme,
      etats: [], denominateur: "EXPOSITION", typeExpositionId: ref.intervention, multiplicateur: ST37.indicateur.multiplicateur } });
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST37.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST37.installation.code} — ${ST37.installation.nom}` });
    await formulaire.getByLabel("Premier jour").fill(ST37.periode.debut);
    await formulaire.getByLabel("Dernier jour").fill(ST37.periode.fin);
    await formulaire.getByLabel("Ventiler par").selectOption({ label: "Chirurgien" });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    // Tableau paginé par dix, trié par code : les chirurgiens des tirs précédents de l'installation fixe repoussent ceux du tir.
    // Tableau et pagination suivent la région du résultat (sœurs, pas enfants) : seuls de l'écran.
    const ecran = page.getByRole("main");
    const tableau = ecran.getByRole("table", { name: ST37.attendus.tableau });
    const ligneFrequent = tableau.getByRole("row", { name: new RegExp(`^${ST37.chirurgiens.frequent.nom} \\(${frequent.code}\\) 0 2 `) });
    const ligneRare = tableau.getByRole("row", { name: new RegExp(`^${ST37.chirurgiens.rare.nom} \\(${rare.code}\\) 1 1 `) });
    await expect(tableau).toBeVisible();
    await allerJusqua(ecran, ligneFrequent);
    await expect(ligneFrequent).toBeVisible();
    await allerJusqua(ecran, ligneRare);
    await expect(ligneRare).toBeVisible();
    await verifierConformite(page);
  });
});
