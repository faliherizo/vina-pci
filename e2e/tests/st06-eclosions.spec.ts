// Catalogue de travail, exigences prouvées ici : EF-021 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import {
  catalogueFixe, creerPatientAuNam, declarerCas, designerProgrammes, installationFixe, nomUnique, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST06 } from "../src/donnees";
import { joursAvant } from "../src/aides";

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/**
 * Catalogues fixes (catégories, mesures) et programmes partagés avec ST-02 / ST-03 (même désignation de surveillance pour tout le
 * tenant : aucun scénario n'en change) ; rend l'identifiant du programme des cas.
 */
async function preparerCatalogues(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, ST06.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST06.tenant, catalogue: programmes }, ST03.programmes.valeur);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST06.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST06.tenant, programmes);
  const categories = await catalogueFixe(request, ST06.tenant, ST06.catalogues.categories.code, ST06.catalogues.categories.libelle);
  const dansCategories = { api: request, tenant: ST06.tenant, catalogue: categories };
  for (const milieu of ST06.milieux) await valeurDuCatalogue(dansCategories, milieu.categorie);
  const mesures = await catalogueFixe(request, ST06.tenant, ST06.catalogues.mesures.code, ST06.catalogues.mesures.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST06.tenant, catalogue: mesures }, ST06.mesure);
  return programme;
}

/** Désignation des catalogues et règle de signal dans l'interface (idempotentes : les mêmes pour tous les tirs). */
async function parametrer(page: Page): Promise<void> {
  await page.goto("/administration/eclosions");
  await page.getByRole("button", { name: "Modifier les catalogues" }).click();
  const catalogues = page.getByRole("dialog");
  await catalogues.getByLabel("Catalogue des catégories d'éclosion").selectOption({ label: libelle(ST06.catalogues.categories) });
  await catalogues.getByLabel("Catalogue des mesures").selectOption({ label: libelle(ST06.catalogues.mesures) });
  await catalogues.getByLabel("Catalogue des programmes").selectOption({ label: libelle(ST03.programmes.catalogue) });
  await verifierConformite(page);
  await catalogues.getByRole("button", { name: "Enregistrer les catalogues" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
  await page.getByRole("button", { name: "Modifier les règles de signal" }).click();
  const regles = page.getByRole("dialog").getByRole("group", { name: libelle(ST02.programme) });
  await regles.getByLabel("Seuil (nombre de cas)").fill(String(ST06.regle.seuil));
  await regles.getByLabel("Fenêtre (jours)").fill(String(ST06.regle.fenetreJours));
  await verifierConformite(page);
  await page.getByRole("dialog").getByRole("button", { name: "Enregistrer les règles" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Choisit le cas dans la liste paginée de la modale (les tirs parallèles en déclarent d'autres entre-temps). */
async function choisirCas(modale: Locator, cas: string): Promise<void> {
  const liste = modale.getByLabel("Cas de surveillance");
  await expect(modale.getByText(/^Page \d+ sur \d+$/)).toBeVisible();
  while (await liste.locator(`option[value="${cas}"]`).count() === 0) {
    const position = await modale.getByText(/^Page \d+ sur \d+$/).textContent();
    await modale.getByRole("button", { name: "Page suivante" }).click();
    await expect(modale.getByText(/^Page \d+ sur \d+$/)).not.toHaveText(position ?? "");
  }
  await liste.selectOption(cas);
}

test.describe("ST-06 — éclosions, en soins de courte durée et en milieu de vie (EF-005)", () => {
  for (const milieu of ST06.milieux) {
    test(`${milieu.exigence} : un signal propose l'investigation ; l'éclosion ouverte rattache un cas justifié et refuse une `
      + "clôture prématurée (CA-1 à CA-4)",
      async ({ page, request }) => {
        // Parcours long (préparation, paramétrage, trois modales, contrôles axe-core) : délai triplé.
        test.slow();

        // Arrange
        const programme = await preparerCatalogues(request);
        await parametrer(page);
        const installation = await installationFixe(request, ST06.tenant, { ...milieu.installation, unites: [] });
        const patient = await creerPatientAuNam(request, ST06.tenant, { nom: nomUnique(ST06.patient.nom), prenom: ST06.patient.prenom,
          dateNaissance: ST06.patient.dateNaissance, nam: valeurUnique(ST06.patient.gabaritNam) });
        const saisie = { patientId: patient, programmeId: programme, installationId: installation, debut: joursAvant(0) };
        await declarerCas(request, ST06.tenant, saisie);
        await declarerCas(request, ST06.tenant, saisie);
        const cas = await declarerCas(request, ST06.tenant, saisie);
        await page.goto("/eclosions");
        await verifierConformite(page);
        await page.getByRole("button", { name: `Ouvrir une éclosion pour ${libelle(ST02.programme)} à ${milieu.installation.code}` })
          .click();
        const ouverture = page.getByRole("dialog");
        const numero = valeurUnique(ST06.gabaritNumero);
        await ouverture.getByLabel("Numéro").fill(numero);
        await ouverture.getByLabel("Catégorie").selectOption({ label: libelle(milieu.categorie) });
        await ouverture.getByLabel("Date de début").fill(joursAvant(ST06.joursAvantDebutEclosion));
        await ouverture.getByRole("checkbox", { name: libelle(ST06.mesure) }).check();
        await verifierConformite(page);
        await ouverture.getByRole("button", { name: "Ouvrir l'éclosion" }).click();
        await expect(page.getByRole("heading", { name: `Éclosion ${numero}` })).toBeVisible();
        await page.getByRole("button", { name: "Rattacher un cas" }).click();
        const rattachement = page.getByRole("dialog");
        await choisirCas(rattachement, cas);
        await rattachement.getByLabel("Justification").fill(ST06.justification);
        await verifierConformite(page);

        // Act
        await rattachement.getByRole("button", { name: "Rattacher le cas" }).click();

        // Assert
        await expect(page.getByRole("dialog")).toBeHidden();
        await expect(page.getByRole("table", { name: "Cas rattachés" }).getByRole("cell", { name: ST06.justification })).toBeVisible();
        await expect(page.getByRole("list", { name: "Ligne du temps" }).getByRole("listitem")).toHaveCount(2);
        await expect(page.getByRole("table", { name: "Cas par date de début" }).getByRole("row")).toHaveCount(2);
        await verifierConformite(page);
        await page.getByRole("button", { name: "Clôturer l'éclosion" }).click();
        await page.getByRole("dialog").getByLabel("Date de fin").fill(joursAvant(ST06.joursAvantCloture));
        await page.getByRole("dialog").getByRole("button", { name: "Clôturer" }).click();
        await expect(page.getByRole("dialog").getByText(ST06.attendus.clotureRefusee)).toBeVisible();
        await verifierConformite(page);
      });
  }
});
