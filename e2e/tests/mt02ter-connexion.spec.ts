import { CLE_JETON, expect, test, type Browser, type Page, type TestInfo } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { MT02TER } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.15, B.8.3

/** Onglet d'un visiteur sans session (aucune connexion préalable), même appareil que le projet en cours (adresse, écran, mobile). */
async function visiteur(navigateur: Browser, info: TestInfo, jetonInitial?: string): Promise<Page> {
  const { baseURL, viewport, isMobile, hasTouch, deviceScaleFactor, userAgent, locale } = info.project.use;
  const appareil = Object.fromEntries(Object.entries({ baseURL, viewport, isMobile, hasTouch, deviceScaleFactor, userAgent, locale })
    .filter(([, valeur]) => valeur !== undefined));
  const contexte = await navigateur.newContext(appareil);
  const page = await contexte.newPage();
  // Sans jeton fourni, la session de l'onglet est marquée fermée (valeur vide) : le jeton initial de développement du serveur Vite
  // ne la rouvre pas, quelle que soit son ancienneté. Seulement au premier document, pour ne pas fermer la session ouverte ensuite.
  await page.addInitScript(([cle, jeton]) => {
    if (sessionStorage.getItem(cle) === null) sessionStorage.setItem(cle, jeton);
  }, [CLE_JETON, jetonInitial ?? ""] as const);
  return page;
}

/** Jeton à la charge lisible mais échu : seule son expiration compte pour le client (le serveur le refuserait de toute façon). */
function jetonEchu(): string {
  const charge = Buffer.from(JSON.stringify({ sub: "developpeur-local", locataire: "inconnu", exp: 1 })).toString("base64url");
  return `entete.${charge}.signature`;
}

test.describe("MT-02 ter — connexion de démonstration et garde de session", () => {
  test("une page demandée sans session mène à la connexion, puis y revient après le choix d'un profil (CA-2)", async ({ browser }, info) => {
    // Arrange
    const page = await visiteur(browser, info);
    await page.goto(MT02TER.pageProtegee);
    await expect(page.getByRole("heading", { level: 1, name: MT02TER.attendus.titreConnexion })).toBeVisible();
    await expect(page.getByRole("heading", { level: 1, name: MT02TER.titrePageProtegee })).toHaveCount(0);
    await verifierConformite(page);

    // Act
    await page.getByRole("button", { name: MT02TER.profil }).click();

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: MT02TER.titrePageProtegee })).toBeVisible();
    await expect(page).toHaveURL(new RegExp(`${MT02TER.pageProtegee}$`));
    await page.context().close();
  });

  test("une session expirée mène à la connexion avec son motif (CA-1)", async ({ browser }, info) => {
    // Arrange
    const page = await visiteur(browser, info, jetonEchu());

    // Act
    await page.goto(MT02TER.pageProtegee);

    // Assert
    await expect(page.getByRole("status").filter({ hasText: MT02TER.attendus.expiree })).toBeVisible();
    await verifierConformite(page);
    await page.context().close();
  });

  test("la page de connexion reste conforme en thème sombre, avis de fermeture affiché (ST-66, CA-5)", async ({ browser }, info) => {
    // Arrange
    const page = await visiteur(browser, info, jetonEchu());
    await page.emulateMedia({ colorScheme: "dark" });

    // Act
    await page.goto(MT02TER.pageProtegee);

    // Assert
    await expect(page.getByRole("status").filter({ hasText: MT02TER.attendus.expiree })).toBeVisible();
    await verifierConformite(page);
    await page.context().close();
  });

  test("la déconnexion ferme la session, qu'un rechargement ne rouvre pas (CA-3)", async ({ page }) => {
    // Arrange
    await page.goto(MT02TER.pageProtegee);
    await expect(page.getByRole("heading", { level: 1, name: MT02TER.titrePageProtegee })).toBeVisible();

    // Act
    await page.getByRole("button", { name: MT02TER.attendus.deconnexion }).click();

    // Assert
    await expect(page.getByRole("status").filter({ hasText: MT02TER.attendus.deconnectee })).toBeVisible();
    await verifierConformite(page);
    await page.reload();
    await expect(page.getByRole("heading", { level: 1, name: MT02TER.attendus.titreConnexion })).toBeVisible();
    await expect(page.getByRole("button", { name: MT02TER.attendus.deconnexion })).toHaveCount(0);
  });
});
