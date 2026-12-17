import { expect, test, type APIRequestContext, type Browser, type Page, type TestInfo } from "../src/session";
import { ADRESSE_API, jetonOperateur, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST68 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.10, B.13.7

const { libelles, attendus } = ST68;

function jetonDeLOperateur(): string {
  return jetonOperateur(ST68.operateur.sujet, ST68.operateur.permissions);
}

/** Opérateur de l'éditeur dans un autre contexte (mêmes adresse et largeur que le projet), jeton de la portée plateforme. */
async function operateur(navigateur: Browser, info: TestInfo): Promise<Page> {
  const { baseURL, viewport } = info.project.use;
  const contexte = await navigateur.newContext({ ...(baseURL === undefined ? {} : { baseURL }), ...(viewport === undefined ? {} : { viewport }) });
  const page = await contexte.newPage();
  await page.addInitScript((jeton) => { sessionStorage.setItem("pci.jeton-developpement", jeton); }, jetonDeLOperateur());
  return page;
}

/** Signale un billet depuis l'écran désigné (capture jointe et attestée), contrôle la modale ouverte et en erreur ; rend son adresse. */
async function signaler(page: Page, titre: string): Promise<string> {
  await page.goto(ST68.ecranSignale);
  await page.getByRole("button", { name: attendus.bouton }).click();
  const modale = page.getByRole("dialog", { name: attendus.modale });
  await expect(modale.getByRole("img")).toBeVisible();
  await modale.getByRole("button", { name: libelles.envoyer }).click();
  await expect(modale.getByText(attendus.titreRequis)).toBeVisible();
  await verifierConformite(page);
  await modale.getByLabel(libelles.titre, { exact: true }).fill(titre);
  await modale.getByRole("radio", { name: ST68.billet.priorite }).check();
  await modale.getByLabel(libelles.description).fill(ST68.billet.description);
  await modale.getByLabel(libelles.consentement).check();
  await modale.getByLabel(libelles.attestation).check();
  await verifierConformite(page);
  await modale.getByRole("button", { name: libelles.envoyer }).click();
  await expect(modale.getByRole("status")).toHaveText(attendus.envoye);
  await modale.getByRole("link", { name: libelles.voirBillet }).click();
  await expect(page.getByRole("heading", { level: 1, name: attendus.fiche })).toBeVisible();
  return new URL(page.url()).pathname;
}

/** Fermeture du billet par un autre opérateur, directement par l'API, pendant que la modale de l'éditeur est ouverte. */
async function fermerEnParallele(api: APIRequestContext, adresse: string): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1${adresse.replace("/soutien/", "/plateforme/")}/statut`, {
    headers: { Authorization: `Bearer ${jetonDeLOperateur()}` }, data: { statut: "FERME" } });
  expect(reponse.status()).toBe(204);
}

/**
 * ST-68 — billetterie de soutien (CA-1, CA-3 à CA-8) : le demandeur signale depuis l'écran où il est, l'éditeur voit le billet dans
 * sa file, affiche la capture (consignée), répond, reclasse et ferme ; le demandeur lit la réponse et la consultation.
 */
test.describe("ST-68 — billetterie de soutien", () => {
  test("un billet signalé avec capture est affiché et traité par l'éditeur, puis la réponse est lue par le demandeur", async ({ browser, page }, info) => {
    // Parcours à deux sessions, quatre contrôles axe-core : délai triplé.
    test.slow();

    // Arrange
    const titre = valeurUnique(ST68.billet.gabaritTitre);
    const reponse = valeurUnique(ST68.reponse.gabaritTexte);
    const adresse = await signaler(page, titre);
    const editeur = await operateur(browser, info);
    await editeur.goto("/plateforme/billets");
    await expect(editeur.getByRole("heading", { level: 1, name: attendus.file })).toBeVisible();
    await expect(editeur.getByRole("region", { name: attendus.synthese })).toBeVisible();
    await verifierConformite(editeur);
    await editeur.goto(adresse.replace("/soutien/", "/plateforme/"));
    await expect(editeur.getByRole("region", { name: titre })).toBeVisible();
    await editeur.getByRole("button", { name: libelles.afficherCapture }).click();
    await expect(editeur.getByRole("img", { name: attendus.capture })).toBeVisible();
    await editeur.getByLabel(libelles.reponse).fill(reponse);
    await verifierConformite(editeur);

    // Act
    await editeur.getByRole("button", { name: libelles.envoyerReponse }).click();

    // Assert
    await expect(editeur.getByRole("region", { name: libelles.fil }).getByText(reponse)).toBeVisible();
    await page.reload();
    const fil = page.getByRole("region", { name: libelles.fil });
    await expect(fil.getByText(reponse)).toBeVisible();
    await expect(fil.getByText(attendus.editeur)).toBeVisible();
    await expect(page.getByRole("region", { name: libelles.consultations })).toContainText(attendus.consultation);
    await verifierConformite(page);
  });

  test("l'éditeur reclasse le billet, puis sa fermeture déjà faite par un autre est refusée en conflit dans la modale", async ({ browser, page, request }, info) => {
    // Parcours à deux sessions, quatre contrôles axe-core dont deux modales : délai triplé.
    test.slow();

    // Arrange
    const titre = valeurUnique(ST68.billet.gabaritTitre);
    const adresse = await signaler(page, titre);
    const editeur = await operateur(browser, info);
    await editeur.goto(adresse.replace("/soutien/", "/plateforme/"));
    await editeur.getByRole("button", { name: libelles.reclasser }).click();
    const reclassement = editeur.getByRole("dialog", { name: libelles.modaleReclassement });
    await reclassement.getByRole("radio", { name: ST68.reclassement.priorite }).check();
    await verifierConformite(editeur);
    await reclassement.getByRole("button", { name: libelles.actionReclasser, exact: true }).click();
    await expect(reclassement).toBeHidden();
    await expect(editeur.getByRole("region", { name: titre })).toContainText(ST68.reclassement.priorite);
    await editeur.getByRole("button", { name: libelles.fermer }).click();
    const fermeture = editeur.getByRole("dialog", { name: libelles.modaleFermeture });
    await fermerEnParallele(request, adresse);

    // Act
    await fermeture.getByRole("button", { name: libelles.fermer }).click();

    // Assert
    await expect(fermeture.getByRole("alert")).toContainText(attendus.transitionInvalide);
    await verifierConformite(editeur);
  });

  test("« Mes billets de soutien » liste les billets du demandeur après un signalement", async ({ page }) => {
    // Arrange
    const titre = valeurUnique(ST68.billet.gabaritTitre);
    await signaler(page, titre);

    // Act
    await page.goto("/soutien/billets");

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: attendus.mesBillets })).toBeVisible();
    await expect(page.getByRole("table", { name: attendus.mesBillets }).getByRole("link").first()).toBeVisible();
    await verifierConformite(page);
  });
});
