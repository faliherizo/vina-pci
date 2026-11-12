import { expect, test } from "@playwright/test";
import { ADRESSE_API, creerCatalogue, creerCorrespondance, creerValeur, jeton, valeurUnique } from "../src/api";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { MT04 } from "../src/donnees";

const { premiereValeur: SARM, secondeValeur: ERV, attendus: ATTENDUS } = MT04;
const CATALOGUES = `${ADRESSE_API}/api/v1/referentiels/catalogues`;

function entetes(tenant: string) {
  return { Authorization: `Bearer ${jeton(tenant)}` };
}

/** MT-04 — catalogues et correspondances de codes : critères CA-1 à CA-5, CA-7 et CA-8. */
test.describe("MT-04 — catalogues et correspondances", () => {
  test("un catalogue créé dans la modale reçoit une valeur en vigueur (CA-1)", async ({ page }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const valeur = valeurUnique(SARM.gabaritCode);
    await page.goto("/administration/catalogues");
    await page.getByRole("button", { name: "Nouveau catalogue" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Code", { exact: true }).fill(code);
    await modale.getByLabel("Libellé français").fill(MT04.catalogue.libelle);
    await modale.getByRole("button", { name: "Enregistrer le catalogue" }).click();
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Valeurs de ${code}` }).click();
    await modale.getByLabel("Code", { exact: true }).fill(valeur);
    await modale.getByLabel("Libellé français").fill(SARM.libelle);
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Ajouter la valeur" }).click();

    // Assert
    await expect(modale.getByRole("row", { name: new RegExp(`^${valeur} — `) })).toContainText(ATTENDUS.enVigueur);
    await verifierConformite(page);
  });

  test(`${SARM.cas} : une valeur déjà présente est refusée avec un message qui dit quoi corriger (CA-2)`, async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const valeur = valeurUnique(SARM.gabaritCode);
    const catalogue = await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeur, SARM.libelle);
    await page.goto("/administration/catalogues");
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Valeurs de ${code}` }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Code", { exact: true }).fill(valeur);
    await modale.getByLabel("Libellé français").fill(SARM.libelle);

    // Act
    await modale.getByRole("button", { name: "Ajouter la valeur" }).click();

    // Assert
    await expect(modale.getByRole("alert")).toContainText(ATTENDUS.valeurDejaUtilisee);
    await verifierConformite(page);
  });

  test(`${SARM.cas} : une valeur retirée reste dans l'historique, hors vigueur (CA-3)`, async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const valeur = valeurUnique(SARM.gabaritCode);
    const catalogue = await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeur, SARM.libelle);
    await page.goto("/administration/catalogues");
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Valeurs de ${code}` }).click();
    const modale = page.getByRole("dialog");
    await modale.getByRole("button", { name: `Retirer ${valeur}` }).click();
    await modale.getByLabel("Date de retrait").fill(MT04.dateRetrait);

    // Act
    await modale.getByRole("button", { name: "Retirer la valeur" }).click();

    // Assert
    await expect(modale.getByRole("row", { name: new RegExp(`^${valeur} — `) })).toContainText(ATTENDUS.horsVigueur);
    await expect(modale.getByRole("button", { name: `Retirer ${valeur}` })).toHaveCount(0);
    await verifierConformite(page);
  });

  test("une correspondance créée dans la modale traduit le code source (CA-4)", async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const valeur = valeurUnique(SARM.gabaritCode);
    const codeSource = valeurUnique(MT04.gabaritCodeSource);
    const catalogue = await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeur, SARM.libelle);
    await page.goto("/administration/catalogues");
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Correspondances de ${code}` }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Système source").fill(MT04.systemeSource);
    await modale.getByLabel("Code source").fill(codeSource);
    await modale.getByLabel("Valeur du catalogue").selectOption({ label: `${valeur} — ${SARM.libelle}` });
    await modale.getByRole("button", { name: "Ajouter la correspondance" }).click();
    await expect(modale.getByRole("row", { name: new RegExp(codeSource) })).toContainText(ATTENDUS.enVigueur);
    await verifierConformite(page);

    // Act
    const resolution = await request.get(`${ADRESSE_API}/api/v1/referentiels/resolutions?systemeSource=${MT04.systemeSource}`
      + `&catalogue=${code}&codeSource=${codeSource}`, { headers: entetes(MT04.tenant) });

    // Assert
    expect(await resolution.json()).toMatchObject({ estResolu: true, valeur: { code: valeur } });
  });

  test("une cible non choisie est expliquée sous la liste des valeurs (CA-6)", async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    await page.goto("/administration/catalogues");
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Correspondances de ${code}` }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Système source").fill(MT04.systemeSource);
    await modale.getByLabel("Code source").fill(valeurUnique(MT04.gabaritCodeSource));

    // Act
    await modale.getByRole("button", { name: "Ajouter la correspondance" }).click();

    // Assert
    await expect(modale.getByText(ATTENDUS.cibleRequise)).toBeVisible();
    await expect(modale.getByLabel("Valeur du catalogue")).toHaveAttribute("aria-invalid", "true");
    await verifierConformite(page);
  });

  test("une seconde correspondance est refusée ; remplacée, elle résout vers la nouvelle cible (CA-5)", async ({ request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const origine = { systemeSource: MT04.systemeSource, codeSource: valeurUnique(MT04.gabaritCodeSource) };
    const catalogue = await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    const sarm = await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeurUnique(SARM.gabaritCode), SARM.libelle);
    const erv = await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeurUnique(ERV.gabaritCode), ERV.libelle);
    const ancienne = await creerCorrespondance({ api: request, tenant: MT04.tenant, catalogue }, origine, sarm);
    const collision = await request.post(`${CATALOGUES}/${catalogue}/correspondances`,
      { headers: entetes(MT04.tenant), data: { ...origine, valeurId: erv } });
    expect(collision.status()).toBe(409);
    await request.post(`${CATALOGUES}/${catalogue}/correspondances/${ancienne}/remplacement`,
      { headers: entetes(MT04.tenant), data: { valeurId: erv, date: MT04.dateRemplacement } });

    // Act
    const resolution = await request.get(`${ADRESSE_API}/api/v1/referentiels/resolutions?systemeSource=${origine.systemeSource}`
      + `&catalogue=${code}&codeSource=${origine.codeSource}&date=${MT04.dateRemplacement}`, { headers: entetes(MT04.tenant) });

    // Assert
    expect(await resolution.json()).toMatchObject({ estResolu: true, valeur: { id: erv } });
  });

  test("un catalogue d'un autre tenant est introuvable et ne résout rien (CA-8)", async ({ request }) => {
    // Arrange
    const code = valeurUnique(MT04.catalogue.gabaritCode);
    const codeSource = valeurUnique(MT04.gabaritCodeSource);
    const catalogue = await creerCatalogue(request, MT04.tenant, code, MT04.catalogue.libelle);
    const sarm = await creerValeur({ api: request, tenant: MT04.tenant, catalogue }, valeurUnique(SARM.gabaritCode), SARM.libelle);
    await creerCorrespondance({ api: request, tenant: MT04.tenant, catalogue }, { systemeSource: MT04.systemeSource, codeSource }, sarm);

    // Act
    const [valeurs, resolution] = await Promise.all([
      request.get(`${CATALOGUES}/${catalogue}/valeurs`, { headers: entetes(MT04.tenantVoisin) }),
      request.get(`${ADRESSE_API}/api/v1/referentiels/resolutions?systemeSource=${MT04.systemeSource}&catalogue=${code}`
        + `&codeSource=${codeSource}`, { headers: entetes(MT04.tenantVoisin) }),
    ]);

    // Assert
    expect(valeurs.status()).toBe(404);
    expect(await resolution.json()).toMatchObject({ estResolu: false });
  });

  test("une installation créée avec un type du catalogue l'affiche dans la liste (CA-7)", async ({ page }) => {
    // Arrange
    const code = valeurUnique(MT04.typeInstallation.gabaritCode);
    await page.goto("/administration/installations");
    await page.getByRole("button", { name: "Nouvelle installation" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Code", { exact: true }).fill(code);
    await modale.getByLabel("Nom", { exact: true }).fill(MT04.typeInstallation.nom);
    await modale.getByLabel("Type d'installation (facultatif)").selectOption({ label: MT04.typeInstallation.type });

    // Act
    await modale.getByRole("button", { name: "Enregistrer l'installation" }).click();

    // Assert
    await filtrerListe(page, code);
    await expect(page.getByRole("row", { name: new RegExp(`^${code} — `) })).toContainText(MT04.typeInstallation.type);
    await verifierConformite(page);
  });
});
