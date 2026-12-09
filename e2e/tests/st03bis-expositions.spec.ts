// Annexe 7.00, critères prouvés ici : A.1.2.2, A.1.7.3 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { catalogueFixe, envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST03BIS, ST04 } from "../src/donnees";

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

async function preparerCatalogue(request: APIRequestContext): Promise<void> {
  const types = await catalogueFixe(request, ST03BIS.tenant, ST03BIS.catalogue.code, ST03BIS.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST03BIS.tenant, catalogue: types }, ST03BIS.ventilateur);
  await valeurDuCatalogue({ api: request, tenant: ST03BIS.tenant, catalogue: types }, ST03BIS.intervention);
}

/** Paramétrage dans l'interface (idempotent) : catalogue des types, puis un mode par type. */
async function parametrer(page: Page): Promise<void> {
  await page.goto("/administration/expositions");
  await page.getByRole("button", { name: "Modifier le catalogue", exact: true }).click();
  await page.getByRole("dialog").getByLabel("Catalogue des types d'exposition").selectOption({ label: libelle(ST03BIS.catalogue) });
  await page.getByRole("dialog").getByRole("button", { name: "Enregistrer le catalogue" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
  await page.getByRole("button", { name: "Modifier les modes de dénombrement" }).click();
  const modes = page.getByRole("dialog");
  await modes.getByLabel(libelle(ST03BIS.ventilateur)).selectOption("JOURS");
  await modes.getByLabel(libelle(ST03BIS.intervention)).selectOption("EVENEMENTS");
  await verifierConformite(page);
  await modes.getByRole("button", { name: "Enregistrer les modes" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

test.describe("ST-03 bis — expositions et dénominateurs", () => {
  test("une ventilation déclarée puis retirée dans la fiche alimente les dénominateurs de la période (CA-1 à CA-3)",
    async ({ page, request }) => {
      // Parcours long (préparation, paramétrage, deux modales, dénominateurs, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      await preparerCatalogue(request);
      await parametrer(page);
      const connecteur = ST03BIS.connecteur.code;
      await installationFixe(request, ST03BIS.tenant, { ...ST03BIS.installation, unites: [ST04.unites.urgence],
        connecteur: { code: connecteur, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
          typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
      const champs = { dossier: valeurUnique(ST04.patient.gabaritDossier), nam: valeurUnique(ST04.patient.gabaritNam),
        nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
        visite: valeurUnique(ST04.visite.gabaritNumero) };
      await envoyerHl7(request, ST03BIS.tenant, connecteur, messageHl7(ST04.admission, { ...champs, controle: valeurUnique("EXP-######"),
        unite: ST04.unites.urgence.code, moment: ST04.moments.admissionHull }));
      const patient = await patientDuDossier(request, ST03BIS.tenant, champs.dossier) ?? "";
      await page.goto(`/patients/${patient}`);
      const section = page.getByRole("region", { name: "Expositions" });
      await section.getByRole("button", { name: "Déclarer une exposition" }).click();
      const declaration = page.getByRole("dialog");
      await declaration.getByLabel("Type d'exposition").selectOption({ label: libelle(ST03BIS.ventilateur) });
      await declaration.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST03BIS.installation.code} — ${ST03BIS.installation.nom}` });
      await declaration.getByLabel("Début").fill(ST03BIS.exposition.debut);
      await verifierConformite(page);
      await declaration.getByRole("button", { name: "Enregistrer l'exposition" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      await section.getByRole("button", { name: `Retirer l'exposition ${libelle(ST03BIS.ventilateur)}` }).click();
      await page.getByRole("dialog").getByLabel("Fin").fill(ST03BIS.exposition.fin);
      await page.getByRole("dialog").getByRole("button", { name: "Retirer" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      await page.goto("/surveillance/denominateurs");
      await page.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST03BIS.installation.code} — ${ST03BIS.installation.nom}` });
      await page.getByLabel("Premier jour").fill(ST03BIS.periode.debut);
      await page.getByLabel("Dernier jour").fill(ST03BIS.periode.fin);

      // Act
      await page.getByRole("button", { name: "Calculer" }).click();

      // Assert
      const tableau = page.getByRole("table", { name: "Dénominateurs de la période" });
      await expect(tableau.getByRole("row", { name: new RegExp(`^${ST03BIS.attendus.patientsJours} `) })).toBeVisible();
      await expect(tableau.getByRole("row", { name: new RegExp(`^${libelle(ST03BIS.ventilateur)} ${ST03BIS.attendus.jours} [1-9]`) }))
        .toBeVisible();
      await verifierConformite(page);
    });
});
