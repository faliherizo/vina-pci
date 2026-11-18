import { expect, test } from "../src/session";
import { ADRESSE_API, creerPatient, jeton } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { EF020 } from "../src/donnees";

/**
 * EF-020 / EF-025 — recherche d'un patient par nom (préfixe) et date de naissance dans l'écran, par valeur exacte d'identifiant par
 * l'API (critères dans le corps, jamais dans l'URL ; recherche par empreinte, sans déchiffrer la base).
 */
test.describe("EF-020 / EF-025 — recherche de patients", () => {
  test("un patient se trouve par son nom et sa date de naissance", async ({ page, request }) => {
    // Arrange
    const patient = await creerPatient(request, EF020.tenant, EF020.patient);
    await page.goto("/patients");
    await page.getByLabel("Nom (début)").fill(patient.nom);
    await page.getByLabel("Date de naissance").fill(EF020.patient.dateNaissance);

    // Act
    await page.getByRole("button", { name: "Rechercher" }).click();

    // Assert
    await expect(page.getByRole("link", { name: patient.nom })).toBeVisible();
    await verifierConformite(page);
  });

  test("une autre date de naissance exclut le patient", async ({ page, request }) => {
    // Arrange
    const patient = await creerPatient(request, EF020.tenant, EF020.patient);
    await page.goto("/patients");
    await page.getByLabel("Nom (début)").fill(patient.nom);
    await page.getByLabel("Date de naissance").fill(EF020.autreDateNaissance);

    // Act
    await page.getByRole("button", { name: "Rechercher" }).click();

    // Assert
    await expect(page.getByText(EF020.attendus.aucun)).toBeVisible();
  });

  test("un patient se trouve par la valeur exacte de son identifiant (EF-025)", async ({ request }) => {
    // Arrange
    const patient = await creerPatient(request, EF020.tenant, EF020.patient);
    const identifiant = { codeType: EF020.patient.identifiants[0]?.codeType, valeur: patient.valeurs[0] };

    // Act
    const reponse = await request.post(`${ADRESSE_API}/api/v1/patients/recherches`, {
      headers: { Authorization: `Bearer ${jeton(EF020.tenant)}` }, data: { identifiant } });

    // Assert
    expect(await reponse.json()).toMatchObject({ total: 1, elements: [{ id: patient.id }] });
  });

  test("une valeur d'identifiant inconnue ne trouve personne (EF-025)", async ({ request }) => {
    // Arrange
    const patient = await creerPatient(request, EF020.tenant, EF020.patient);
    const identifiant = { codeType: EF020.patient.identifiants[0]?.codeType, valeur: `${patient.valeurs[0] ?? ""}9` };

    // Act
    const reponse = await request.post(`${ADRESSE_API}/api/v1/patients/recherches`, {
      headers: { Authorization: `Bearer ${jeton(EF020.tenant)}` }, data: { identifiant } });

    // Assert
    expect(await reponse.json()).toMatchObject({ total: 0 });
  });
});
