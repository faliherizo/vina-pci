// Annexe 7.00, critères prouvés ici : A.4.2 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EFT-005 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { catalogueFixe, envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique } from "../src/api";
import { libelleValeur } from "../src/aides";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { A77, messageHl7, ST04, ST05 } from "../src/donnees";

/** Catalogues fixes des agents et des motifs de ST-05, désignés par l'API (la désignation à l'écran est prouvée par ST-05). */
async function parametresAlertes(request: APIRequestContext): Promise<void> {
  const agents = await catalogueFixe(request, A77.tenant, ST05.catalogues.agents.code, ST05.catalogues.agents.libelle);
  await valeurDuCatalogue({ api: request, tenant: A77.tenant, catalogue: agents }, ST05.agent);
  const motifs = await catalogueFixe(request, A77.tenant, ST05.catalogues.motifsFin.code, ST05.catalogues.motifsFin.libelle);
  await valeurDuCatalogue({ api: request, tenant: A77.tenant, catalogue: motifs }, ST05.motifFin);
}

/** Le nouvel agent est ajouté au catalogue des agents dans l'écran des catalogues (configuration du tenant, aucun code). */
async function ajouterAgent(page: Page, agent: { readonly code: string; readonly libelle: string }): Promise<void> {
  await page.goto("/administration/catalogues");
  await filtrerListe(page, ST05.catalogues.agents.code);
  await page.getByRole("button", { name: `Valeurs de ${ST05.catalogues.agents.code}` }).click();
  const modale = page.getByRole("dialog");
  await modale.getByLabel("Code", { exact: true }).fill(agent.code);
  await modale.getByLabel("Libellé français").fill(agent.libelle);
  await modale.getByRole("button", { name: "Ajouter la valeur" }).click();
  await expect(modale.getByRole("row", { name: new RegExp(`^${agent.code} — `) })).toBeVisible();
}

/** Désigne le catalogue des agents dans les paramètres des alertes (idempotent, même choix que ST-05). */
async function designer(page: Page): Promise<void> {
  await page.goto("/administration/alertes");
  await page.getByRole("button", { name: "Modifier les paramètres" }).click();
  const parametres = page.getByRole("dialog");
  await parametres.getByLabel("Catalogue des agents (BMR)").selectOption({ label: libelleValeur(ST05.catalogues.agents) });
  await parametres.getByLabel("Catalogue des motifs de fin de portage").selectOption({ label: libelleValeur(ST05.catalogues.motifsFin) });
  await parametres.getByRole("button", { name: "Enregistrer les paramètres" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** A.7.7 — créer de nouvelles alertes selon les besoins ; scénarios : e2e/scenarios/a77-nouvel-agent.md. */
test.describe("A.7.7 — nouvel agent d'alerte ajouté par le tenant", () => {
  test("un agent ajouté au catalogue déclenche ses propres alertes au transfert du porteur", async ({ page, request }) => {
    // Parcours long (catalogue, paramètres, ADT, fiche, modale, file des alertes) : délai triplé.
    test.slow();

    // Arrange
    await parametresAlertes(request);
    const agent = { code: valeurUnique(A77.agent.gabaritCode), libelle: A77.agent.libelle };
    await ajouterAgent(page, agent);
    await designer(page);
    await installationFixe(request, A77.tenant, { ...ST05.installation, unites: [ST04.unites.urgence, ST04.unites.medecine],
      connecteur: { code: ST05.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
        typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
    const champs = { dossier: valeurUnique(ST04.patient.gabaritDossier), nam: valeurUnique(ST04.patient.gabaritNam),
      nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
      visite: valeurUnique(ST04.visite.gabaritNumero) };
    await envoyerHl7(request, A77.tenant, ST05.connecteur.code, messageHl7(ST04.admission, { ...champs, controle: valeurUnique("A77-######"),
      unite: ST04.unites.urgence.code, moment: ST04.moments.admissionHull }));
    const patient = await patientDuDossier(request, A77.tenant, champs.dossier) ?? "";
    await page.goto(`/patients/${patient}`);
    await page.getByRole("button", { name: "Déclarer un portage" }).click();
    const declaration = page.getByRole("dialog");
    await declaration.getByLabel("Agent").selectOption({ label: libelleValeur(agent) });
    await declaration.getByLabel("Date de début").fill(A77.portage.debut);
    await declaration.getByRole("button", { name: "Enregistrer le portage" }).click();
    await expect(page.getByRole("dialog")).toBeHidden();

    // Act
    await envoyerHl7(request, A77.tenant, ST05.connecteur.code, messageHl7(ST04.transfert, { ...champs, controle: valeurUnique("A77-######"),
      unite: ST04.unites.medecine.code, moment: ST04.moments.transfert }));

    // Assert
    await page.goto("/alertes");
    const alerte = page.getByRole("row").filter({ has: page.locator(`a[href="/patients/${patient}"]`) });
    await expect(alerte).toHaveCount(1);
    await expect(alerte.getByRole("button", { name: new RegExp(`^Accuser l'alerte ${agent.code} — `) })).toBeVisible();
    await verifierConformite(page);
  });
});
