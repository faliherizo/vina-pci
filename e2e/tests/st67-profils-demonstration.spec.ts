import { CLE_JETON, expect, test, type Browser, type BrowserContext, type Page, type TestInfo } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { ST67 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.11, B.1.15

/** Contextes ouverts par l'essai en cours, fermés après lui quelle que soit son issue. */
const ouverts: BrowserContext[] = [];

/** Onglet sans session (marquée fermée), même appareil que le projet en cours : la page de connexion s'y affiche. */
async function visiteur(navigateur: Browser, info: TestInfo): Promise<Page> {
  const { baseURL, viewport, isMobile, hasTouch, deviceScaleFactor, userAgent, locale } = info.project.use;
  const appareil = Object.fromEntries(Object.entries({ baseURL, viewport, isMobile, hasTouch, deviceScaleFactor, userAgent, locale })
    .filter(([, valeur]) => valeur !== undefined));
  const contexte = await navigateur.newContext(appareil);
  ouverts.push(contexte);
  const page = await contexte.newPage();
  await page.addInitScript((cle) => {
    if (sessionStorage.getItem(cle) === null) sessionStorage.setItem(cle, "");
  }, CLE_JETON);
  return page;
}

/** Session ouverte par le bouton du profil, puis page protégée demandée. */
async function ouvrir(page: Page, profil: string, chemin: string): Promise<void> {
  await page.goto(ST67.pageConnexion);
  await page.getByRole("button", { name: profil }).click();
  await page.waitForURL((adresse) => !adresse.pathname.startsWith(ST67.pageConnexion));
  await page.goto(chemin);
}

/** ST-67 — profils métier de démonstration (CA-3) : proposés à la connexion locale, chacun avec ses seuls droits (CA-2). */
test.describe("ST-67 — profils métier de démonstration", () => {
  test.afterEach(async () => {
    await Promise.all(ouverts.splice(0).map((contexte) => contexte.close()));
  });

  test("la page de connexion propose les six profils métier", async ({ browser }, info) => {
    // Arrange
    const page = await visiteur(browser, info);

    // Act
    await page.goto(ST67.pageConnexion);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST67.attendus.titreConnexion })).toBeVisible();
    await expect(page.getByRole("button")).toContainText(ST67.profils);
    await verifierConformite(page);
  });

  test("le microbiologiste lit le registre des cas", async ({ browser }, info) => {
    // Connexion par le profil, deux navigations et un contrôle axe-core dans un nouveau contexte : délai triplé.
    test.slow();

    // Arrange
    const page = await visiteur(browser, info);

    // Act
    await ouvrir(page, ST67.lecture.profil, ST67.lecture.page);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST67.lecture.titre })).toBeVisible();
    await verifierConformite(page);
  });

  test("le pilote applicatif se voit refuser les cas de surveillance", async ({ browser }, info) => {
    // Connexion par le profil, deux navigations et un contrôle axe-core dans un nouveau contexte : délai triplé.
    test.slow();

    // Arrange
    const page = await visiteur(browser, info);

    // Act
    await ouvrir(page, ST67.sansPatient.profil, ST67.sansPatient.page);

    // Assert
    await expect(page.getByRole("alert").filter({ hasText: ST67.sansPatient.refus })).toBeVisible();
    await verifierConformite(page);
  });
});
