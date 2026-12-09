import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, creerCatalogue, creerValeur, designerLaboratoire, designerProgrammes, jeton, jetonPlateforme, jetonSujet, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { A31 } from "../src/donnees";

const ACCES = `${ADRESSE_API}/api/v1/acces`;

type Catalogue = (typeof A31.catalogues)[keyof typeof A31.catalogues];

/**
 * Organisation inscrite pour ce seul test : le jeu de référence n'y a jamais été importé, quelle que soit la base. Son administrateur
 * initial donne un rôle de surveillance à l'utilisateur du jeton de développement ; rend le tenant.
 */
async function organisationNeuve(request: APIRequestContext): Promise<string> {
  const inscription = await request.post(`${ADRESSE_API}/api/v1/plateforme/locataires`, {
    headers: { Authorization: `Bearer ${jetonPlateforme()}` },
    data: { code: valeurUnique(A31.locataire.gabaritCode), nom: A31.locataire.nom, languesActives: A31.locataire.languesActives,
      fuseauHoraire: A31.locataire.fuseauHoraire, administrateurInitial: A31.locataire.administrateurInitial } });
  expect(inscription.status()).toBe(201);
  const tenant = ((await inscription.json()) as { id: string }).id;
  const admin = { Authorization: `Bearer ${jetonSujet(tenant, A31.locataire.administrateurInitial)}` };
  const role = await request.post(`${ACCES}/roles`, { headers: admin, data: { code: valeurUnique(A31.role.gabaritCode),
    nom: A31.role.nom, permissions: A31.role.permissions } });
  const utilisateur = await request.post(`${ACCES}/utilisateurs`, { headers: admin, data: A31.utilisateur });
  const roleId = ((await role.json()) as { id: string }).id;
  const utilisateurId = ((await utilisateur.json()) as { id: string }).id;
  const attribution = await request.post(`${ACCES}/utilisateurs/${utilisateurId}/attributions`, { headers: admin, data: { roleId } });
  expect(attribution.status()).toBe(201);
  return tenant;
}

/** Catalogue créé avec toutes ses valeurs (nomenclature du jeu) ; rend son identifiant. */
async function catalogue(request: APIRequestContext, tenant: string, gabarit: Catalogue): Promise<string> {
  const id = await creerCatalogue(request, tenant, gabarit.code, gabarit.libelle);
  for (const valeur of gabarit.valeurs) await creerValeur({ api: request, tenant, catalogue: id }, valeur.code, valeur.libelle);
  return id;
}

/** Programmes à la nomenclature SPIN désignés, et catalogues du laboratoire portant les codes des exemples. */
async function catalogueSpin(request: APIRequestContext, tenant: string): Promise<void> {
  await designerProgrammes(request, tenant, await catalogue(request, tenant, A31.catalogues.programmes));
  await designerLaboratoire(request, tenant, { catalogueOrganismesId: await catalogue(request, tenant, A31.catalogues.organismes),
    catalogueSpecimensId: await catalogue(request, tenant, A31.catalogues.specimens), codesObservationOrganisme: [] });
}

/**
 * A.3.1, A.5.3 — nomenclature SPIN dans les catalogues de l'organisation, et exemples concrets de règles de surveillance (jeu de
 * définitions de référence, ST-31) importés en brouillons ; scénarios : e2e/scenarios/exigences-a-completes.md.
 */
test.describe("A.3.1 / A.5.3 — nomenclature SPIN et exemples de règles", () => {
  test("le jeu de référence se traduit dans la nomenclature de l'organisation et s'importe en brouillons", async ({ page, request }) => {
    // Parcours long (inscription d'une organisation, trois catalogues, import, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const tenant = await organisationNeuve(request);
    await catalogueSpin(request, tenant);
    await page.addInitScript((valeur) => { sessionStorage.setItem("pci.jeton-developpement", valeur); }, jeton(tenant));
    await page.goto("/administration/surveillance");
    await page.getByRole("button", { name: A31.attendus.importer }).click();
    const modale = page.getByRole("dialog", { name: A31.attendus.modale });

    // Act
    await modale.getByRole("button", { name: A31.attendus.confirmer }).click();

    // Assert
    await expect(modale).toBeHidden();
    const lignes = page.getByRole("table", { name: "Définitions", exact: true }).getByRole("row").filter({ has: page.getByRole("cell") });
    await expect(lignes.filter({ hasText: A31.attendus.libelleExemple }).filter({ hasText: A31.attendus.etat }))
      .toHaveCount(A31.exemples.length);
    await expect(lignes.filter({ hasText: A31.ligneExemple })).toHaveCount(A31.exemples.length);
    await verifierConformite(page);
  });
});
