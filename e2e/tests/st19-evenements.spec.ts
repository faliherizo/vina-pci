import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, creerPatientAuNam, installationFixe, jeton, jetonSujet, nomUnique, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST19 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.2.3

/** Jour propre au tir, dans une année révolue : le rapport de ce jour ne compte que les événements de ce tir. */
function jourDesEvenements(): string {
  const decalage = Number(valeurUnique("###")) % 360;
  return new Date(Date.UTC(ST19.anneeEvenements, 0, 2 + decalage)).toISOString().slice(0, 10);
}

/** Formulaire « complication DACD » à champ de liste « issue », publié par l'approbateur fictif ; rend son identifiant et ceux des issues. */
async function formulairePublie(request: APIRequestContext): Promise<{ readonly id: string; readonly issues: readonly string[] }> {
  const catalogue = await catalogueFixe(request, ST19.tenant, ST19.catalogue.code, ST19.catalogue.libelle);
  const issues = await Promise.all(Object.values(ST19.issues).map((issue) => valeurDuCatalogue({ api: request, tenant: ST19.tenant, catalogue }, issue)));
  const creation = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires`, { headers: { Authorization: `Bearer ${jeton(ST19.tenant)}` },
    data: { code: valeurUnique(ST19.formulaire.gabaritCode), libelles: { "fr-CA": ST19.formulaire.libelle }, champs: [{ code: ST19.formulaire.champ.code,
      libelles: { "fr-CA": ST19.formulaire.champ.libelle }, type: "LISTE", estObligatoire: true, catalogueId: catalogue }] } });
  expect(creation.status()).toBe(201);
  const id = ((await creation.json()) as { id: string }).id;
  const publication = await request.post(`${ADRESSE_API}/api/v1/configuration/formulaires/${id}/publication`, {
    headers: { Authorization: `Bearer ${jetonSujet(ST19.tenant, ST19.approbateur)}` }, data: {} });
  expect(publication.status()).toBe(204);
  return { id, issues };
}

/**
 * ST-19 — rapport des événements (A.4.12, A.1.2.7) : un formulaire « complication DACD » publié par l'organisation, deux événements
 * saisis pour un patient fictif (colectomie, décès) ; l'écran les répartit par issue et les détaille sans nom de patient.
 */
test.describe("ST-19 — rapport des événements", () => {
  test("les complications du jour sont réparties par issue et détaillées, sans renseignement nominatif", async ({ page, request }) => {
    // Arrange
    const formulaire = await formulairePublie(request);
    const installation = await installationFixe(request, ST19.tenant, { ...ST19.installation, unites: [] });
    const nom = nomUnique(ST19.patient.nom);
    const patient = await creerPatientAuNam(request, ST19.tenant, { nom, prenom: ST19.patient.prenom, dateNaissance: ST19.patient.dateNaissance,
      nam: valeurUnique(ST19.patient.gabaritNam) });
    const jour = jourDesEvenements();
    const saisies = await Promise.all(formulaire.issues.map((issue, rang) => request.post(`${ADRESSE_API}/api/v1/patients/${patient}/evenements`, {
      headers: { Authorization: `Bearer ${jeton(ST19.tenant)}` }, data: { formulaireId: formulaire.id, installationId: installation,
        moment: `${jour}T0${String(8 + rang)}:00`, valeurs: { [ST19.formulaire.champ.code]: issue } } })));
    expect(saisies.map((saisie) => saisie.status())).toEqual(formulaire.issues.map(() => 201));
    await page.goto("/analytique/evenements");
    await page.getByLabel("Formulaire").selectOption(formulaire.id);
    await page.getByLabel("Champ de répartition").selectOption({ label: ST19.formulaire.champ.libelle });
    await page.getByLabel("Installation").selectOption({ label: `${ST19.installation.code} — ${ST19.installation.nom}` });
    await page.getByLabel("Du", { exact: true }).fill(jour);
    await page.getByLabel("Au", { exact: true }).fill(jour);
    await verifierConformite(page);

    // Act
    await page.getByRole("button", { name: "Produire le rapport" }).click();

    // Assert
    await expect(page.getByText(ST19.attendus.total)).toBeVisible();
    const repartition = page.getByRole("table", { name: "Répartition par valeur" });
    await expect(repartition.getByRole("row", { name: new RegExp(ST19.issues.colectomie.libelle) })).toContainText(/\D1$/);
    await expect(repartition.getByRole("row", { name: new RegExp(ST19.issues.deces.libelle) })).toContainText(/\D1$/);
    const detail = page.getByRole("table", { name: "Détail des événements" });
    await expect(detail.getByRole("link")).toHaveCount(2);
    await expect(detail).not.toContainText(nom);
    await verifierConformite(page);
  });

  test("un rapport incomplet ou une période inversée est expliqué, l'écran restant conforme", async ({ page, request }) => {
    // Arrange
    const formulaire = await formulairePublie(request);
    await installationFixe(request, ST19.tenant, { ...ST19.installation, unites: [] });
    await page.goto("/analytique/evenements");
    await page.getByRole("button", { name: "Produire le rapport" }).click();
    await expect(page.getByRole("alert")).toContainText(ST19.attendus.incomplet);
    await verifierConformite(page);
    await page.getByLabel("Formulaire").selectOption(formulaire.id);
    await page.getByLabel("Champ de répartition").selectOption({ label: ST19.formulaire.champ.libelle });
    await page.getByLabel("Installation").selectOption({ label: `${ST19.installation.code} — ${ST19.installation.nom}` });
    await page.getByLabel("Du", { exact: true }).fill(`${String(ST19.anneeEvenements)}-12-31`);
    await page.getByLabel("Au", { exact: true }).fill(`${String(ST19.anneeEvenements)}-01-01`);

    // Act
    await page.getByRole("button", { name: "Produire le rapport" }).click();

    // Assert
    await expect(page.getByText(ST19.attendus.periodeRefusee)).toBeVisible();
    await verifierConformite(page);
  });
});

