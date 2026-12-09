// Catalogue de travail, exigences prouvées ici : EF-013 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import { ADRESSE_API, catalogueFixe, installationFixe, jeton, valeurFixe, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST03, ST06, ST50 } from "../src/donnees";

/** Milieu de courte durée de ST-06 (installation et catégorie) ; ST-06 en exige au moins deux (données validées). */
const [MILIEU] = ST06.milieux as [(typeof ST06.milieux)[number], ...typeof ST06.milieux];

/**
 * Catalogues de ST-06 (catégories, mesures) avec la correspondance des codes du système maison, et désignation identique à celle de
 * ST-06 (programmes de ST-03) ; le catalogue des agents déjà désigné est conservé : le fichier ne porte aucun agent.
 */
async function cataloguesFixes(request: APIRequestContext): Promise<void> {
  const tenant = ST50.tenant;
  const categories = await catalogueFixe(request, tenant, ST06.catalogues.categories.code, ST06.catalogues.categories.libelle);
  await valeurFixe({ api: request, tenant, catalogue: categories }, { ...MILIEU.categorie, codeSource: ST50.codesSource.categorie },
    ST50.systemeSource);
  const mesures = await catalogueFixe(request, tenant, ST06.catalogues.mesures.code, ST06.catalogues.mesures.libelle);
  await valeurFixe({ api: request, tenant, catalogue: mesures }, { ...ST06.mesure, codeSource: ST50.codesSource.mesure }, ST50.systemeSource);
  const programmes = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  const actuels = (await (await request.get(`${ADRESSE_API}/api/v1/eclosions/parametres`, { headers: autorisation })).json()) as
    { readonly catalogueAgentsId?: string | null };
  const reponse = await request.post(`${ADRESSE_API}/api/v1/eclosions/parametres/catalogues`, { headers: autorisation,
    data: { catalogueCategoriesId: categories, catalogueAgentsId: actuels.catalogueAgentsId ?? null, catalogueMesuresId: mesures,
      catalogueProgrammesId: programmes } });
  if (reponse.status() !== 204) throw new Error(`Désignation des catalogues d'éclosion refusée : ${String(reponse.status())}`);
}

/** Fichier au gabarit publié : une éclosion récente, une clôturée hors profondeur, une catégorie sans correspondance ; données fictives. */
function fichierAuGabarit(numero: string) {
  const { codesSource: codes, eclosions } = ST50;
  const installation = MILIEU.installation.code;
  const lignes = [ST50.entete,
    [numero, installation, codes.categorie, "", codes.mesure, eclosions.recente.debut, eclosions.recente.cloture].join(","),
    [`${numero}-A`, installation, codes.categorie, "", "", eclosions.ancienne.debut, eclosions.ancienne.cloture].join(","),
    [`${numero}-I`, installation, codes.categorieInconnue, "", "", eclosions.recente.debut, ""].join(",")];
  return { name: ST50.fichier, mimeType: "text/csv", buffer: Buffer.from(lignes.join("\r\n"), "utf-8") };
}

const volume = (rapport: Locator, terme: string) => rapport.getByText(terme, { exact: true }).locator("xpath=following-sibling::dd");

/** Ouvre la modale des éclosions (aucun type d'identifiant), renseigne le système source, joint le fichier, contrôle et lance. */
async function reprendre(page: Page, fichier: ReturnType<typeof fichierAuGabarit>): Promise<void> {
  await page.getByRole("button", { name: "Reprendre des éclosions" }).click();
  const modale = page.getByRole("dialog");
  await expect(modale.getByLabel("Type d'identifiant du patient")).toHaveCount(0);
  await modale.getByLabel("Système source des codes").fill(ST50.systemeSource);
  await modale.getByLabel("Fichier des éclosions").setInputFiles(fichier);
  await verifierConformite(page);
  await modale.getByRole("button", { name: "Lancer la reprise" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Catalogues et installation ; page de la reprise ouverte et conforme ; rend le numéro de l'éclosion récente et son fichier. */
async function preparer(page: Page, request: APIRequestContext) {
  await cataloguesFixes(request);
  await installationFixe(request, ST50.tenant, { ...MILIEU.installation, unites: [] });
  await page.goto("/administration/reprise");
  await verifierConformite(page);
  const numero = valeurUnique(ST50.gabaritNumero);
  return { numero, fichier: fichierAuGabarit(numero) };
}

/** Identifiant de l'éclosion de ce numéro, cherchée page par page au registre (plus récentes d'abord). */
async function eclosionDuNumero(request: APIRequestContext, numero: string): Promise<string> {
  const autorisation = { Authorization: `Bearer ${jeton(ST50.tenant)}` };
  for (let page = 1; page <= 50; page += 1) {
    const reponse = await request.get(`${ADRESSE_API}/api/v1/eclosions?page=${String(page)}&taille=100`, { headers: autorisation });
    const lot = (await reponse.json()) as { readonly elements: readonly { readonly id: string; readonly numero: string }[];
      readonly totalPages: number };
    const trouvee = lot.elements.find((eclosion) => eclosion.numero === numero);
    if (trouvee !== undefined) return trouvee.id;
    if (page >= lot.totalPages) break;
  }
  throw new Error(`Éclosion ${numero} introuvable au registre`);
}

const rapportDeReprise = (page: Page) => page.getByRole("region", { name: /Rapport de la reprise du/ });

test.describe("ST-50 — reprise des éclosions du système maison", () => {
  test("l'éclosion au gabarit est reprise et la catégorie sans correspondance est rapportée sans sa valeur (CA-2, CA-5, CA-7)",
    async ({ page, request }) => {
      // Parcours long (préparation, reprise, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      const { fichier } = await preparer(page, request);

      // Act
      await reprendre(page, fichier);

      // Assert
      const rapport = rapportDeReprise(page);
      await expect(volume(rapport, "Lignes lues")).toHaveText(ST50.attendus.premiere.lues);
      await expect(volume(rapport, "Reprises")).toHaveText(ST50.attendus.premiere.reprises);
      await expect(volume(rapport, "Hors portée")).toHaveText(ST50.attendus.premiere.horsProfondeur);
      await expect(volume(rapport, "Rejetées")).toHaveText(ST50.attendus.premiere.rejetees);
      const rejets = rapport.getByRole("table", { name: "Lignes rejetées" });
      await expect(rejets.getByRole("cell", { name: ST50.attendus.motifCategorieInconnue })).toBeVisible();
      await expect(rejets).not.toContainText(ST50.codesSource.categorieInconnue);
      await verifierConformite(page);
    });

  test("la fiche de l'éclosion reprise montre son origine, sa période et ses mesures (CA-4)", async ({ page, request }) => {
    // Parcours long (préparation, reprise, fiche, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const { numero, fichier } = await preparer(page, request);
    await reprendre(page, fichier);
    const eclosion = await eclosionDuNumero(request, numero);

    // Act
    await page.goto(`/eclosions/${eclosion}`);

    // Assert
    await expect(page.getByRole("heading", { name: `Éclosion ${numero}` })).toBeVisible();
    await expect(page.getByText(ST50.attendus.origine, { exact: true })).toBeVisible();
    await expect(page.getByText(`${ST06.mesure.code} — ${ST06.mesure.libelle}`)).toBeVisible();
    await expect(page.getByRole("button", { name: "Clôturer l'éclosion" })).toHaveCount(0);
    await verifierConformite(page);
  });

  test("la relance du même fichier ne crée aucun doublon et s'ajoute à l'historique (CA-6)", async ({ page, request }) => {
    // Parcours long (préparation, deux reprises, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const { fichier } = await preparer(page, request);
    await reprendre(page, fichier);

    // Act
    await reprendre(page, fichier);

    // Assert
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Doublons")).toHaveText(ST50.attendus.relance.doublons);
    await expect(volume(rapport, "Reprises")).toHaveText(ST50.attendus.relance.reprises);
    await expect(page.getByRole("table", { name: "Reprises effectuées" })).toBeVisible();
    await verifierConformite(page);
  });
});
