// Catalogue de travail, exigences prouvées ici : EF-013 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Locator, type Page } from "../src/session";
import { catalogueFixe, envoyerHl7, installationFixe, nomUnique, patientDeLIdentifiant, valeurFixe, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, ST05, ST47 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.6.10

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Catalogues des agents et des motifs de ST-05, avec la correspondance des codes du système maison. */
async function cataloguesFixes(request: APIRequestContext): Promise<void> {
  const agents = await catalogueFixe(request, ST47.tenant, ST05.catalogues.agents.code, ST05.catalogues.agents.libelle);
  await valeurFixe({ api: request, tenant: ST47.tenant, catalogue: agents }, ST47.agent, ST47.systemeSource);
  const motifs = await catalogueFixe(request, ST47.tenant, ST05.catalogues.motifsFin.code, ST05.catalogues.motifsFin.libelle);
  await valeurFixe({ api: request, tenant: ST47.tenant, catalogue: motifs }, ST47.motifFin, ST47.systemeSource);
}

/** Désignation des catalogues dans l'interface (idempotente : la même que ST-05). */
async function designer(page: Page): Promise<void> {
  await page.goto("/administration/alertes");
  await page.getByRole("button", { name: "Modifier les paramètres" }).click();
  const parametres = page.getByRole("dialog");
  await parametres.getByLabel("Catalogue des agents (BMR)").selectOption({ label: libelle(ST05.catalogues.agents) });
  await parametres.getByLabel("Catalogue des motifs de fin de portage").selectOption({ label: libelle(ST05.catalogues.motifsFin) });
  await parametres.getByRole("button", { name: "Enregistrer les paramètres" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

/** Patient admis par le flux ADT de ST-04 ; son numéro de dossier sert d'identifiant dans le fichier de reprise. */
async function patientAdmis(request: APIRequestContext): Promise<string> {
  await installationFixe(request, ST47.tenant, { ...ST05.installation, unites: [ST04.unites.urgence],
    connecteur: { code: ST05.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, ST47.tenant, ST05.connecteur.code, messageHl7(ST04.admission, { dossier, nam: valeurUnique(ST04.patient.gabaritNam),
    nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
    visite: valeurUnique(ST04.visite.gabaritNumero), controle: valeurUnique("ST47-######"), unite: ST04.unites.urgence.code,
    moment: ST04.moments.admissionHull }));
  return dossier;
}

/** Fichier au gabarit publié : un portage actif, un portage levé hors profondeur, un patient inconnu ; données fictives seulement. */
function fichierAuGabarit(dossier: string) {
  const ancien = ST47.portages.anciennementLeve;
  const lignes = [ST47.entete, [dossier, ST47.agent.codeSource, ST47.portages.actif.debut, "", ""].join(","),
    [dossier, ST47.agent.codeSource, ancien.debut, ancien.fin, ST47.motifFin.codeSource].join(","),
    [ST47.dossierInconnu, ST47.agent.codeSource, ST47.portages.actif.debut, "", ""].join(",")];
  return { name: ST47.fichier, mimeType: "text/csv", buffer: Buffer.from(lignes.join("\r\n"), "utf-8") };
}

const volume = (rapport: Locator, terme: string) => rapport.getByText(terme, { exact: true }).locator("xpath=following-sibling::dd");

/** Portée saisie dans la modale (ST-52) : date « Reprendre depuis » et agents retenus ; absente, celle proposée (deux ans). */
interface PorteeSaisie {
  readonly depuis?: string;
  readonly agents?: string;
}

/** Ouvre la modale, renseigne le type d'identifiant, le système source et la portée, joint le fichier, contrôle la modale et lance la reprise. */
async function reprendre(page: Page, fichier: ReturnType<typeof fichierAuGabarit>, portee: PorteeSaisie = {}): Promise<void> {
  await page.getByRole("button", { name: "Reprendre des portages" }).click();
  const modale = page.getByRole("dialog");
  await modale.getByLabel("Type d'identifiant du patient").selectOption(ST47.typeIdentifiant);
  await modale.getByLabel("Système source des codes").fill(ST47.systemeSource);
  if (portee.depuis !== undefined) await modale.getByLabel("Reprendre depuis").fill(portee.depuis);
  if (portee.agents !== undefined) await modale.getByLabel("Agents à reprendre (facultatif)").fill(portee.agents);
  await modale.getByLabel("Fichier des portages").setInputFiles(fichier);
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

/** ST-53, ST-54 : fichier décrit (identité et origine désignées) d'un usager absent de la plateforme ; données fictives seulement. */
function fichierDecrit(nam: string) {
  const { creation } = ST47;
  const notes = `"${creation.noteRepetee.repeat(creation.repetitions).trim()}"`;
  const ligne = [nam, ST47.agent.codeSource, ST47.portages.actif.debut, "", "", nomUnique(creation.nom), creation.prenom,
    creation.naissance, notes, creation.prelevement, creation.resultat];
  return { name: ST47.fichier, mimeType: "text/csv", buffer: Buffer.from([creation.entete, ligne.join(",")].join("\r\n"), "utf-8") };
}

/** Reprise d'un fichier décrit : type NAM (portée du tenant, ST-53), identité et origine désignées colonne par colonne. */
async function reprendreDecrit(page: Page, fichier: ReturnType<typeof fichierDecrit>): Promise<void> {
  await page.getByRole("button", { name: "Reprendre des portages" }).click();
  const modale = page.getByRole("dialog");
  await modale.getByLabel("Type d'identifiant du patient").selectOption(ST47.creation.typeIdentifiant);
  await modale.getByLabel("Système source des codes").fill(ST47.systemeSource);
  await modale.getByRole("radio", { name: "Décrit ci-dessous" }).check();
  for (const [donnee, colonne] of Object.entries(ST47.creation.colonnes)) {
    await modale.getByLabel(`Colonne : ${donnee}`, { exact: true }).fill(colonne);
  }
  await modale.getByLabel("Fichier des portages").setInputFiles(fichier);
  await verifierConformite(page);
  await modale.getByRole("button", { name: "Lancer la reprise" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

const rapportDeReprise = (page: Page) => page.getByRole("region", { name: /Rapport de la reprise du/ });

test.describe("ST-47 — reprise du système maison « Service de protection des infections »", () => {
  test("les portages au gabarit sont repris et la ligne fautive est rapportée sans sa valeur (CA-2, CA-5)", async ({ page, request }) => {
    // Parcours long (préparation, désignation, reprise, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const fichier = await preparer(page, request);

    // Act
    await reprendre(page, fichier);

    // Assert
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Lignes lues")).toHaveText(ST47.attendus.premiere.lues);
    await expect(volume(rapport, "Reprises")).toHaveText(ST47.attendus.premiere.reprises);
    await expect(volume(rapport, "Hors portée")).toHaveText(ST47.attendus.premiere.horsProfondeur);
    await expect(volume(rapport, "Rejetées")).toHaveText(ST47.attendus.premiere.rejetees);
    const rejets = rapport.getByRole("table", { name: "Lignes rejetées" });
    await expect(rejets.getByRole("cell", { name: ST47.attendus.motifPatientIntrouvable })).toBeVisible();
    await expect(rejets).not.toContainText(ST47.dossierInconnu);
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
    await expect(volume(rapport, "Doublons")).toHaveText(ST47.attendus.relance.doublons);
    await expect(volume(rapport, "Reprises")).toHaveText(ST47.attendus.relance.reprises);
    await expect(page.getByRole("table", { name: "Reprises effectuées" })).toBeVisible();
    await verifierConformite(page);
  });

  test("ST-52 : une date « Reprendre depuis » antérieure reprend la levée ancienne et figure au rapport (CA-2, CA-6, CA-7)", async ({ page,
    request }) => {
    // Parcours long (préparation, désignation, reprise, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const fichier = await preparer(page, request);

    // Act
    await reprendre(page, fichier, { depuis: ST47.portee.depuis });

    // Assert
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Reprises")).toHaveText(ST47.attendus.depuis2011.reprises);
    await expect(volume(rapport, "Hors portée")).toHaveText(ST47.attendus.depuis2011.horsProfondeur);
    await expect(volume(rapport, "Rejetées")).toHaveText(ST47.attendus.depuis2011.rejetees);
    await expect(volume(rapport, "Repris depuis")).toContainText(ST47.attendus.depuis2011.depuisAffiche);
    await verifierConformite(page);
  });

  test("ST-52 : un agent non retenu place ses portages hors portée (CA-4, CA-7)", async ({ page, request }) => {
    // Parcours long (préparation, désignation, reprise, contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    const fichier = await preparer(page, request);

    // Act
    await reprendre(page, fichier, { depuis: ST47.portee.depuis, agents: ST47.portee.agentNonRetenu });

    // Assert
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Reprises")).toHaveText(ST47.attendus.agentNonRetenu.reprises);
    await expect(volume(rapport, "Hors portée")).toHaveText(ST47.attendus.agentNonRetenu.horsProfondeur);
    await expect(volume(rapport, "Rejetées")).toHaveText(ST47.attendus.agentNonRetenu.rejetees);
    await expect(volume(rapport, "Agents repris")).toHaveText(ST47.attendus.agentNonRetenu.agentsAffiches);
    await verifierConformite(page);
  });

  test("ST-53, ST-54 : l'usager absent est créé et l'origine figure, repliée, sous son portage (CA-3)", async ({ page, request }) => {
    // Parcours long (préparation, reprise décrite, fiche, contrôles axe-core dans deux états) : délai triplé.
    test.slow();

    // Arrange
    await preparer(page, request);
    const nam = valeurUnique(ST47.creation.gabaritNam);
    await reprendreDecrit(page, fichierDecrit(nam));
    const rapport = rapportDeReprise(page);
    await expect(volume(rapport, "Reprises")).toHaveText(ST47.creation.attendus.reprises);
    await expect(volume(rapport, "Rejetées")).toHaveText(ST47.creation.attendus.rejetees);
    const patient = await patientDeLIdentifiant(request, ST47.tenant, { codeType: ST47.creation.typeIdentifiant, valeur: nam });
    await page.goto(`/patients/${patient ?? "absent"}`);
    const tableau = page.getByRole("table", { name: ST47.creation.attendus.tableau });
    await verifierConformite(page);

    // Act
    await tableau.getByText(ST47.creation.attendus.origine).click();

    // Assert
    await expect(tableau.getByText(ST47.creation.attendus.prelevementAffiche)).toBeVisible();
    const cellule = tableau.locator("details[open]").locator("xpath=ancestor::td");
    const largeurs = await cellule.evaluate((td) => ({ cellule: td.getBoundingClientRect().width, contenu: td.scrollWidth }));
    expect(largeurs.contenu).toBeLessThanOrEqual(Math.ceil(largeurs.cellule));
    await verifierConformite(page);
  });
});
