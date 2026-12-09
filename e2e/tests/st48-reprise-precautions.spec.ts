// Catalogue de travail, exigences prouvées ici : EF-013 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import { catalogueFixe, envoyerHl7, installationFixe, nomUnique, valeurFixe, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, ST05, ST48 } from "../src/donnees";

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Catalogues des précautions de ST-04, avec la correspondance des codes du système maison. */
async function cataloguesFixes(request: APIRequestContext): Promise<void> {
  const { catalogues, valeurs } = ST04;
  const types = await catalogueFixe(request, ST48.tenant, catalogues.types.code, catalogues.types.libelle);
  await valeurFixe({ api: request, tenant: ST48.tenant, catalogue: types }, { ...valeurs.type, codeSource: ST48.codesSource.type },
    ST48.systemeSource);
  const motifs = await catalogueFixe(request, ST48.tenant, catalogues.motifs.code, catalogues.motifs.libelle);
  await valeurFixe({ api: request, tenant: ST48.tenant, catalogue: motifs }, { ...valeurs.motif, codeSource: ST48.codesSource.motif },
    ST48.systemeSource);
  const levees = await catalogueFixe(request, ST48.tenant, catalogues.motifsLevee.code, catalogues.motifsLevee.libelle);
  await valeurFixe({ api: request, tenant: ST48.tenant, catalogue: levees },
    { ...valeurs.motifLevee, codeSource: ST48.codesSource.motifLevee }, ST48.systemeSource);
}

/** Désignation des catalogues dans l'interface (idempotente : la même que ST-04). */
async function designer(page: Page): Promise<void> {
  const { catalogues } = ST04;
  await page.goto("/administration/precautions");
  await page.getByRole("button", { name: "Modifier les paramètres" }).click();
  const parametres = page.getByRole("dialog");
  await parametres.getByLabel("Catalogue des types de précaution").selectOption({ label: libelle(catalogues.types) });
  await parametres.getByLabel("Catalogue des motifs", { exact: true }).selectOption({ label: libelle(catalogues.motifs) });
  await parametres.getByLabel("Catalogue des motifs de levée").selectOption({ label: libelle(catalogues.motifsLevee) });
  await parametres.getByRole("button", { name: "Enregistrer les paramètres" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Patient admis par le flux ADT de ST-04 dans l'installation de ST-05 ; son dossier sert d'identifiant dans le fichier. */
async function patientAdmis(request: APIRequestContext): Promise<string> {
  await installationFixe(request, ST48.tenant, { ...ST05.installation, unites: [ST04.unites.urgence],
    connecteur: { code: ST05.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, ST48.tenant, ST05.connecteur.code, messageHl7(ST04.admission, { dossier, nam: valeurUnique(ST04.patient.gabaritNam),
    nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
    visite: valeurUnique(ST04.visite.gabaritNumero), controle: valeurUnique("ST48-######"), unite: ST04.unites.urgence.code,
    moment: ST04.moments.admissionHull }));
  return dossier;
}

/** Fichier au gabarit publié : une précaution en cours, une levée hors profondeur, une installation inconnue ; données fictives. */
function fichierAuGabarit(dossier: string) {
  const { codesSource: codes, precautions } = ST48;
  const ancienne = precautions.anciennementLevee;
  const installation = ST05.installation.code;
  const lignes = [ST48.entete, [dossier, installation, codes.type, codes.motif, precautions.enCours.debut, "", ""].join(","),
    [dossier, installation, codes.type, codes.motif, ancienne.debut, ancienne.fin, codes.motifLevee].join(","),
    [dossier, ST48.installationInconnue, codes.type, codes.motif, precautions.enCours.debut, "", ""].join(",")];
  return { name: ST48.fichier, mimeType: "text/csv", buffer: Buffer.from(lignes.join("\r\n"), "utf-8") };
}

const volume = (rapport: Locator, terme: string) => rapport.getByText(terme, { exact: true }).locator("xpath=following-sibling::dd");

/** Ouvre la modale des précautions, renseigne le type d'identifiant et le système source, joint le fichier, contrôle et lance. */
async function reprendre(page: Page, fichier: ReturnType<typeof fichierAuGabarit>): Promise<void> {
  await page.getByRole("button", { name: "Reprendre des précautions" }).click();
  const modale = page.getByRole("dialog");
  await modale.getByLabel("Type d'identifiant du patient").selectOption(ST48.typeIdentifiant);
  await modale.getByLabel("Système source des codes").fill(ST48.systemeSource);
  await modale.getByLabel("Fichier des précautions").setInputFiles(fichier);
  await verifierConformite(page);
  await modale.getByRole("button", { name: "Lancer la reprise" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Catalogues, désignation et patient admis ; page de la reprise ouverte et conforme ; rend le fichier au gabarit de ce patient. */
async function preparer(page: Page, request: APIRequestContext): Promise<ReturnType<typeof fichierAuGabarit>> {
  await cataloguesFixes(request);
  await designer(page);
  const fichier = fichierAuGabarit(await patientAdmis(request));
  await page.goto("/administration/reprise");
  await verifierConformite(page);
  return fichier;
}

const rapportDeReprise = (page: Page) => page.getByRole("region", { name: /Rapport de la reprise du/ });

test.describe("ST-48 — reprise des précautions additionnelles du système maison", () => {
  test("les précautions au gabarit sont reprises et l'installation inconnue est rapportée sans sa valeur (CA-2, CA-5)",
    async ({ page, request }) => {
      // Parcours long (préparation, désignation, reprise, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      const fichier = await preparer(page, request);

      // Act
      await reprendre(page, fichier);

      // Assert
      const rapport = rapportDeReprise(page);
      await expect(volume(rapport, "Lignes lues")).toHaveText(ST48.attendus.premiere.lues);
      await expect(volume(rapport, "Reprises")).toHaveText(ST48.attendus.premiere.reprises);
      await expect(volume(rapport, "Hors portée")).toHaveText(ST48.attendus.premiere.horsProfondeur);
      await expect(volume(rapport, "Rejetées")).toHaveText(ST48.attendus.premiere.rejetees);
      const rejets = rapport.getByRole("table", { name: "Lignes rejetées" });
      await expect(rejets.getByRole("cell", { name: ST48.attendus.motifInstallationInconnue })).toBeVisible();
      await expect(rejets).not.toContainText(ST48.installationInconnue);
      await verifierConformite(page);
    });

  test("la relance du même fichier ne crée aucun doublon et s'ajoute à l'historique (CA-6)", async ({ page, request }) => {
    // Parcours long (préparation, désignation, deux reprises, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const fichier = await preparer(page, request);
    await reprendre(page, fichier);

    // Act
    await reprendre(page, fichier);

    // Assert
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Doublons")).toHaveText(ST48.attendus.relance.doublons);
    await expect(volume(rapport, "Reprises")).toHaveText(ST48.attendus.relance.reprises);
    await expect(page.getByRole("table", { name: "Reprises effectuées" })).toBeVisible();
    await verifierConformite(page);
  });
});
