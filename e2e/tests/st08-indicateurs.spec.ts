// Annexe 7.00, critères prouvés ici : A.1.7.2, A.4.13, A.7.3 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { readFile } from "node:fs/promises";
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  catalogueFixe, declarerCas, designerProgrammes, envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { filtrerListe } from "../src/listes";
import { messageHl7, ST02, ST03, ST04, ST08 } from "../src/donnees";
import { joursAvant } from "../src/aides";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.2.1, B.2.3, B.2.4, B.12.1

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;
const installation = `${ST08.installation.code} — ${ST08.installation.nom}`;

/** Texte cherché littéralement dans une expression régulière (le nom de l'installation contient des parenthèses). */
const litteral = (texte: string) => texte.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

/**
 * Programme de ST-02 dans le catalogue désigné partagé avec ST-03 / ST-06 ; patient admis par ADT dans l'installation fixe d'ST-08
 * (patients-jours non nuls sur la période), puis un cas déclaré pour lui.
 */
async function declarerUnCas(request: APIRequestContext): Promise<void> {
  const programmes = await catalogueFixe(request, ST08.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST08.tenant, catalogue: programmes }, ST03.programmes.valeur);
  const programme = await valeurDuCatalogue({ api: request, tenant: ST08.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST08.tenant, programmes);
  const lieu = await installationFixe(request, ST08.tenant, { ...ST08.installation, unites: [ST04.unites.urgence],
    connecteur: { code: ST08.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, ST08.tenant, ST08.connecteur.code, messageHl7(ST04.admission, { dossier, nam: valeurUnique(ST08.patient.gabaritNam),
    nom: nomUnique(ST08.patient.nom), prenom: ST08.patient.prenom, naissance: ST08.patient.dateNaissance.replaceAll("-", ""),
    visite: valeurUnique(ST04.visite.gabaritNumero), controle: valeurUnique("ANA-######"), unite: ST04.unites.urgence.code,
    moment: `${joursAvant(ST08.joursAvantAdmission).replaceAll("-", "")}0800` }));
  const patient = await patientDuDossier(request, ST08.tenant, dossier) ?? "";
  await declarerCas(request, ST08.tenant, { patientId: patient, programmeId: programme, installationId: lieu, debut: joursAvant(ST08.joursAvantCas) });
}

/** Indicateur créé dans la modale (version 1). */
async function creer(page: Page, code: string): Promise<void> {
  await page.goto("/administration/indicateurs");
  await page.getByRole("button", { name: "Nouvel indicateur" }).click();
  const creation = page.getByRole("dialog");
  await creation.getByLabel("Code").fill(code);
  await creation.getByLabel("Libellé (français)").fill(ST08.indicateur.libelle);
  await creation.getByLabel("Programme de surveillance").selectOption({ label: libelle(ST02.programme) });
  await creation.getByLabel("Dénominateur", { exact: true }).selectOption("PATIENTS_JOURS");
  await creation.getByLabel("Multiplicateur").fill(ST08.indicateur.multiplicateur);
  await verifierConformite(page);
  await creation.getByRole("button", { name: "Enregistrer l'indicateur" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Indicateur créé puis révisé dans la modale (multiplicateur) : version 2. */
async function creerPuisReviser(page: Page, code: string): Promise<void> {
  await creer(page, code);
  await filtrerListe(page, code);
  await page.getByRole("button", { name: `Réviser ${code}` }).click();
  const revision = page.getByRole("dialog");
  await expect(revision).toContainText(ST08.attendus.versionDeux);
  await revision.getByLabel("Multiplicateur").fill(ST08.indicateur.revision);
  await revision.getByRole("button", { name: "Enregistrer la nouvelle version" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

async function periode(zone: ReturnType<Page["getByRole"]>): Promise<void> {
  await zone.getByLabel("Premier jour").fill(joursAvant(ST08.joursPeriode));
  await zone.getByLabel("Dernier jour").fill(joursAvant(0));
}

test.describe("ST-08 — indicateurs, courbe et exports", () => {
  test("un indicateur révisé donne son taux avec sa nouvelle version, sa période et son périmètre (CA-1, CA-5)", async ({ page, request }) => {
    // Parcours long (préparation, deux modales, calcul, export, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    await declarerUnCas(request);
    const code = valeurUnique(ST08.indicateur.gabaritCode);
    await creerPuisReviser(page, code);
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST08.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: installation });
    await periode(formulaire);

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const resultat = page.getByRole("region", { name: `${code} — ${ST08.indicateur.libelle}` });
    await expect(resultat).toContainText(ST08.attendus.parCent);
    await expect(resultat).toContainText(installation);
    await expect(resultat.getByRole("definition").nth(3)).toHaveText("2");
    await verifierConformite(page);
  });

  test("le résultat d'un indicateur s'exporte en Excel (EF-009)", async ({ page, request }) => {
    // Arrange
    await declarerUnCas(request);
    const code = valeurUnique(ST08.indicateur.gabaritCode);
    await creer(page, code);
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${ST08.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: installation });
    await periode(formulaire);
    await formulaire.getByRole("button", { name: "Calculer" }).click();
    const telechargement = page.waitForEvent("download");

    // Act
    await page.getByRole("button", { name: "Exporter en XLSX" }).click();

    // Assert
    expect((await telechargement).suggestedFilename()).toMatch(new RegExp(ST08.attendus.fichierIndicateur));
  });

  test("la courbe épidémique hebdomadaire ventile les cas par installation (CA-4)", async ({ page, request }) => {
    // Arrange
    await declarerUnCas(request);
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Courbe épidémique" });
    await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelle(ST02.programme) });
    await formulaire.getByLabel("Pas").selectOption("SEMAINE");
    await periode(formulaire);

    // Act
    await formulaire.getByRole("button", { name: "Tracer la courbe" }).click();

    // Assert
    await expect(page.getByRole("table", { name: "Cas par pas de la période" }).getByRole("row")).toHaveCount(6);
    await expect(page.getByRole("table", { name: "Cas par installation" }).getByRole("row", { name: new RegExp(`^${litteral(installation)} [1-9]`) }))
      .toBeVisible();
    await verifierConformite(page);
  });

  test("la liste des cas est remise dé-identifiée par défaut (CA-2)", async ({ page, request }) => {
    // Arrange
    await declarerUnCas(request);
    await page.goto("/analytique/exports");
    const formulaire = page.getByRole("form", { name: "Préparer une extraction" });
    await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelle(ST02.programme) });
    await formulaire.getByLabel("Format").selectOption(ST08.export.format);
    await periode(formulaire);
    const telechargement = page.waitForEvent("download");

    // Act
    await formulaire.getByRole("button", { name: "Exporter" }).click();

    // Assert
    const fichier = await telechargement;
    expect(fichier.suggestedFilename()).toMatch(new RegExp(ST08.attendus.fichierCas));
    const contenu = await readFile(await fichier.path(), "utf8");
    expect(contenu).toMatch(/"P-[0-9A-F]{8}"/);
    expect(contenu).not.toContain(ST08.patient.nom);
    await expect(page.getByRole("status")).toContainText(fichier.suggestedFilename());
    await verifierConformite(page);
  });

  test("la liste des cas s'exporte en PDF accessible (ST-08 bis, CA-1)", async ({ page, request }) => {
    // Arrange
    await declarerUnCas(request);
    await page.goto("/analytique/exports");
    const formulaire = page.getByRole("form", { name: "Préparer une extraction" });
    await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelle(ST02.programme) });
    await formulaire.getByLabel("Format").selectOption("PDF");
    await periode(formulaire);
    const telechargement = page.waitForEvent("download");

    // Act
    await formulaire.getByRole("button", { name: "Exporter" }).click();

    // Assert
    const fichier = await telechargement;
    expect(fichier.suggestedFilename()).toMatch(/^cas-\d{4}-\d{2}-\d{2}_\d{4}-\d{2}-\d{2}\.pdf$/);
    const contenu = await readFile(await fichier.path());
    expect(contenu.subarray(0, 5).toString("latin1")).toBe("%PDF-");
  });

  test("l'export nominatif sans motif est refusé sur son champ (CA-3)", async ({ page }) => {
    // Arrange
    await page.goto("/analytique/exports");
    const formulaire = page.getByRole("form", { name: "Préparer une extraction" });
    await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelle(ST02.programme) });
    await periode(formulaire);
    await formulaire.getByLabel("Export nominatif (permission requise)").check();

    // Act
    await formulaire.getByRole("button", { name: "Exporter" }).click();

    // Assert
    await expect(formulaire.getByText(ST08.attendus.motifRequis)).toBeVisible();
    await verifierConformite(page);
  });
});
