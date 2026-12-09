// Catalogue de travail, exigences prouvées ici : EF-016 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext } from "../src/session";
import { ADRESSE_API, creerCatalogue, creerValeur, designerLaboratoire, designerProgrammes, jeton, jetonPlateforme, jetonSujet,
  valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST31 } from "../src/donnees";

const ACCES = `${ADRESSE_API}/api/v1/acces`;

/**
 * Tenant inscrit pour ce seul test : le jeu de référence n'y est jamais importé, quelle que soit la base (une base déjà servie aux E2E
 * a tout importé dans le tenant de démonstration). Son administrateur initial donne un rôle de surveillance à l'utilisateur du jeton de
 * développement ; rend le tenant.
 */
async function tenantNeuf(request: APIRequestContext): Promise<string> {
  const inscription = await request.post(`${ADRESSE_API}/api/v1/plateforme/locataires`, {
    headers: { Authorization: `Bearer ${jetonPlateforme()}` },
    data: { code: valeurUnique(ST31.locataire.gabaritCode), nom: ST31.locataire.nom, languesActives: ST31.locataire.languesActives,
      fuseauHoraire: ST31.locataire.fuseauHoraire, administrateurInitial: ST31.locataire.administrateurInitial } });
  const tenant = ((await inscription.json()) as { id: string }).id;
  const admin = { Authorization: `Bearer ${jetonSujet(tenant, ST31.locataire.administrateurInitial)}` };
  const role = await request.post(`${ACCES}/roles`, { headers: admin, data: { code: valeurUnique(ST31.role.gabaritCode),
    nom: ST31.role.nom, permissions: ST31.role.permissions } });
  const utilisateur = await request.post(`${ACCES}/utilisateurs`, { headers: admin, data: ST31.utilisateur });
  const roleId = ((await role.json()) as { id: string }).id;
  const utilisateurId = ((await utilisateur.json()) as { id: string }).id;
  const attribution = await request.post(`${ACCES}/utilisateurs/${utilisateurId}/attributions`, { headers: admin, data: { roleId } });
  expect(attribution.status()).toBe(201);
  return tenant;
}

/** Programmes et organismes désignés, chacun avec la valeur qu'attend la définition de référence la plus simple. */
async function designerLesCatalogues(request: APIRequestContext, tenant: string): Promise<void> {
  const programmes = await creerCatalogue(request, tenant, ST31.programmes.code, ST31.programmes.libelle);
  await creerValeur({ api: request, tenant, catalogue: programmes }, ST31.programmes.valeur.code, ST31.programmes.valeur.libelle);
  await designerProgrammes(request, tenant, programmes);
  const organismes = await creerCatalogue(request, tenant, ST31.organismes.code, ST31.organismes.libelle);
  await creerValeur({ api: request, tenant, catalogue: organismes }, ST31.organismes.valeur.code, ST31.organismes.valeur.libelle);
  const specimens = await creerCatalogue(request, tenant, ST31.specimens.code, ST31.specimens.libelle);
  await designerLaboratoire(request, tenant, { catalogueSpecimensId: specimens, catalogueOrganismesId: organismes,
    codesObservationOrganisme: [] });
}

/** ST-31 (UI-85) : la confirmation d'import du jeu de référence est conforme, et la fermer n'importe rien. */
test.describe("ST-31 — jeu de définitions de référence", () => {
  test("la modale d'import est conforme et se ferme sans rien importer", async ({ page, request }) => {
    // Arrange
    const tenant = await tenantNeuf(request);
    await designerLesCatalogues(request, tenant);
    await page.addInitScript((valeur) => { sessionStorage.setItem("pci.jeton-developpement", valeur); }, jeton(tenant));
    await page.goto("/administration/surveillance");
    const importer = page.getByRole("button", { name: "Importer 1 définition en brouillon" });
    await importer.click();
    const modale = page.getByRole("dialog", { name: "Importer le jeu de référence" });
    await expect(modale.getByRole("button", { name: "Confirmer l'import" })).toBeVisible();
    await verifierConformite(page);

    // Act
    await page.keyboard.press("Escape");

    // Assert
    await expect(modale).toBeHidden();
    await expect(importer).toBeFocused();
    await expect(importer).toBeEnabled();
  });
});
