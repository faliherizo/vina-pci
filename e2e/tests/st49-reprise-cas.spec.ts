// Catalogue de travail, exigences prouvées ici : EF-013 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, creerPatientAuNam, designerProgrammes, installationFixe, jeton, nomUnique, valeurDuCatalogue, valeurFixe,
  valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03, ST49 } from "../src/donnees";

/**
 * Catalogues de ST-02 (programmes de ST-03, états et motifs du workflow), avec la correspondance des codes du système maison ;
 * désignation idempotente, identique à celle de ST-02.
 */
async function cataloguesFixes(request: APIRequestContext): Promise<void> {
  const tenant = ST49.tenant;
  const programmes = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  await valeurFixe({ api: request, tenant, catalogue: programmes }, { ...ST02.programme, codeSource: ST49.codesSource.programme },
    ST49.systemeSource);
  await designerProgrammes(request, tenant, programmes);
  const etats = await catalogueFixe(request, tenant, ST02.catalogues.etats.code, ST02.catalogues.etats.libelle);
  await valeurFixe({ api: request, tenant, catalogue: etats }, { ...ST02.etats.confirme, codeSource: ST49.codesSource.etat },
    ST49.systemeSource);
  const motifs = await catalogueFixe(request, tenant, ST02.catalogues.motifs.code, ST02.catalogues.motifs.libelle);
  await valeurDuCatalogue({ api: request, tenant, catalogue: motifs }, ST02.motif);
  const reponse = await request.post(`${ADRESSE_API}/api/v1/surveillance/parametres/workflow/catalogues`, {
    headers: { Authorization: `Bearer ${jeton(tenant)}` }, data: { catalogueEtatsId: etats, catalogueMotifsId: motifs },
  });
  if (reponse.status() !== 204) throw new Error(`Désignation du workflow refusée : ${String(reponse.status())}`);
}

/** Patient du tenant au NAM unique du tir et installation de ST-02 ; rend le NAM, identifiant du patient dans le fichier. */
async function patientEtInstallation(request: APIRequestContext): Promise<{ readonly patient: string; readonly nam: string }> {
  await installationFixe(request, ST49.tenant, { ...ST02.installation, unites: [] });
  const nam = valeurUnique(ST49.patient.gabaritNam);
  const patient = await creerPatientAuNam(request, ST49.tenant, { nom: nomUnique(ST49.patient.nom), prenom: ST49.patient.prenom,
    dateNaissance: ST49.patient.dateNaissance, nam });
  return { patient, nam };
}

/** Fichier au gabarit publié : un cas récent, un cas hors profondeur, un programme sans correspondance ; données fictives. */
function fichierAuGabarit(nam: string) {
  const { codesSource: codes, cas } = ST49;
  const installation = ST02.installation.code;
  const lignes = [ST49.entete, [nam, installation, codes.programme, codes.etat, cas.recent.debut].join(","),
    [nam, installation, codes.programme, codes.etat, cas.ancien.debut].join(","),
    [nam, installation, codes.programmeInconnu, codes.etat, cas.recent.debut].join(",")];
  return { name: ST49.fichier, mimeType: "text/csv", buffer: Buffer.from(lignes.join("\r\n"), "utf-8") };
}

const volume = (rapport: Locator, terme: string) => rapport.getByText(terme, { exact: true }).locator("xpath=following-sibling::dd");

/** Ouvre la modale des cas, renseigne le type d'identifiant et le système source, joint le fichier, contrôle et lance. */
async function reprendre(page: Page, fichier: ReturnType<typeof fichierAuGabarit>): Promise<void> {
  await page.getByRole("button", { name: "Reprendre des cas" }).click();
  const modale = page.getByRole("dialog");
  await modale.getByLabel("Type d'identifiant du patient").selectOption(ST49.typeIdentifiant);
  await modale.getByLabel("Système source des codes").fill(ST49.systemeSource);
  await modale.getByLabel("Fichier des cas").setInputFiles(fichier);
  await verifierConformite(page);
  await modale.getByRole("button", { name: "Lancer la reprise" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Catalogues, workflow, patient et installation ; page de la reprise ouverte et conforme ; rend le patient et son fichier. */
async function preparer(page: Page, request: APIRequestContext) {
  await cataloguesFixes(request);
  const { patient, nam } = await patientEtInstallation(request);
  await page.goto("/administration/reprise");
  await verifierConformite(page);
  return { patient, fichier: fichierAuGabarit(nam) };
}

const rapportDeReprise = (page: Page) => page.getByRole("region", { name: /Rapport de la reprise du/ });

test.describe("ST-49 — reprise des cas de surveillance du système maison", () => {
  test("le cas au gabarit est repris et le programme sans correspondance est rapporté sans sa valeur (CA-2, CA-5)",
    async ({ page, request }) => {
      // Parcours long (préparation, reprise, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      const { fichier } = await preparer(page, request);

      // Act
      await reprendre(page, fichier);

      // Assert
      const rapport = rapportDeReprise(page);
      await expect(volume(rapport, "Lignes lues")).toHaveText(ST49.attendus.premiere.lues);
      await expect(volume(rapport, "Reprises")).toHaveText(ST49.attendus.premiere.reprises);
      await expect(volume(rapport, "Hors portée")).toHaveText(ST49.attendus.premiere.horsProfondeur);
      await expect(volume(rapport, "Rejetées")).toHaveText(ST49.attendus.premiere.rejetees);
      const rejets = rapport.getByRole("table", { name: "Lignes rejetées" });
      await expect(rejets.getByRole("cell", { name: ST49.attendus.motifProgrammeInconnu })).toBeVisible();
      await expect(rejets).not.toContainText(ST49.codesSource.programmeInconnu);
      await verifierConformite(page);
    });

  test("le cas repris figure à la fiche du patient avec son origine (CA-2, ADR 0053)", async ({ page, request }) => {
    // Parcours long (préparation, reprise, fiche, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const { patient, fichier } = await preparer(page, request);
    await reprendre(page, fichier);

    // Act
    await page.goto(`/patients/${patient}`);

    // Assert
    const tableau = page.getByRole("table", { name: ST49.attendus.tableauDuPatient });
    await expect(tableau.getByRole("cell", { name: ST49.attendus.origine })).toBeVisible();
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
    await expect(volume(rapport, "Doublons")).toHaveText(ST49.attendus.relance.doublons);
    await expect(volume(rapport, "Reprises")).toHaveText(ST49.attendus.relance.reprises);
    await expect(page.getByRole("table", { name: "Reprises effectuées" })).toBeVisible();
    await verifierConformite(page);
  });
});
