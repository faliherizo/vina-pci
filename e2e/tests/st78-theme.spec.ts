import { expect, test, type Page } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { ST78 } from "../src/donnees";

const { libelles, attendus } = ST78;

/** Luminance relative (WCAG) du fond de la page, lue sur le style calculé du corps. */
async function luminanceDuFond(page: Page): Promise<number> {
  return page.evaluate(() => {
    const [r, v, b] = (getComputedStyle(document.body).backgroundColor.match(/\d+/gu) ?? []).map(Number);
    const lineaire = (canal = 0) => { const c = canal / 255; return c <= 0.039_28 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4; };
    return 0.2126 * lineaire(r) + 0.7152 * lineaire(v) + 0.0722 * lineaire(b);
  });
}

async function attendreFondSombre(page: Page): Promise<void> {
  await expect.poll(() => luminanceDuFond(page)).toBeLessThanOrEqual(attendus.luminanceMaxFondSombre);
}

async function attendreFondClair(page: Page): Promise<void> {
  await expect.poll(() => luminanceDuFond(page)).toBeGreaterThanOrEqual(attendus.luminanceMinFondClair);
}

/**
 * ST-78 — le fond de la page ne vire plus au noir malgré l'utilisateur : il suit l'appareil par défaut, mais l'utilisateur impose
 * clair ou sombre depuis Mon espace ou par le bouton du bandeau, et ce choix survit au rechargement. Chaque état est contrôlé
 * (axe-core, débordement, cibles, chevauchements) dans les deux thèmes.
 */
test.describe("ST-78 — thème clair ou sombre choisi par l'utilisateur", () => {
  test("CA-1 : sans choix, le fond suit l'appareil passé en mode sombre la nuit", async ({ page }) => {
    // Arrange
    await page.emulateMedia({ colorScheme: "light" });
    await page.goto(ST78.ecranQuelconque);
    await attendreFondClair(page);

    // Act
    await page.emulateMedia({ colorScheme: "dark" });

    // Assert
    await attendreFondSombre(page);
    await expect(page.getByRole("button", { name: new RegExp(`^${libelles.boutonVersClair}`, "u") })).toBeVisible();
    await verifierConformite(page);
  });

  test("CA-2 et CA-3 : le bouton du bandeau rend le fond clair sur un appareil sombre, et le choix survit au rechargement", async ({ page }) => {
    // Arrange
    await page.emulateMedia({ colorScheme: "dark" });
    await page.goto(ST78.ecranQuelconque);
    await attendreFondSombre(page);

    // Act
    await page.getByRole("button", { name: new RegExp(`^${libelles.boutonVersClair}`, "u") }).click();

    // Assert
    await attendreFondClair(page);
    await expect(page.getByRole("button", { name: new RegExp(`^${libelles.boutonVersSombre}`, "u") })).toBeVisible();
    expect(await page.evaluate((cle) => localStorage.getItem(cle), ST78.cleStockage)).toBe("clair");
    await page.reload();
    await attendreFondClair(page);
    await verifierConformite(page);
  });

  test("CA-4 et CA-5 : Mon espace applique le thème sombre dès le choix, l'annonce, et reste conforme dans les deux thèmes", async ({ page }) => {
    // Arrange
    await page.emulateMedia({ colorScheme: "light" });
    await page.goto(ST78.ecran);
    await expect(page.getByRole("heading", { level: 1, name: libelles.titre })).toBeVisible();
    await expect(page.getByRole("radio", { name: libelles.appareil })).toBeChecked();
    await verifierConformite(page);

    // Act
    await page.getByRole("radio", { name: libelles.sombre, exact: true }).check();

    // Assert
    await expect(page.getByRole("status").filter({ hasText: attendus.enregistre })).toBeVisible();
    await attendreFondSombre(page);
    await verifierConformite(page);
    await page.goto(ST78.ecranQuelconque);
    await attendreFondSombre(page);
  });

  test("CA-4 : revenir à « Celui de l'appareil » applique le thème de l'appareil, l'annonce et efface le choix imposé", async ({ page }) => {
    // Arrange
    await page.emulateMedia({ colorScheme: "light" });
    await page.goto(ST78.ecran);
    await page.getByRole("radio", { name: libelles.sombre, exact: true }).check();
    await attendreFondSombre(page);

    // Act
    await page.getByRole("radio", { name: libelles.appareil }).check();

    // Assert
    await attendreFondClair(page);
    await expect(page.getByRole("status").filter({ hasText: attendus.enregistre })).toBeVisible();
    expect(await page.evaluate((cle) => localStorage.getItem(cle), ST78.cleStockage)).toBeNull();
  });

  test("le choix se fait au clavier seul (WCAG 2.1.1)", async ({ page }) => {
    // Arrange
    await page.emulateMedia({ colorScheme: "light" });
    await page.goto(ST78.ecran);
    await page.getByRole("radio", { name: libelles.appareil }).focus();

    // Act
    await page.keyboard.press("ArrowDown");

    // Assert
    await expect(page.getByRole("radio", { name: libelles.clair, exact: true })).toBeChecked();
    await expect(page.getByRole("radio", { name: libelles.clair, exact: true })).toBeFocused();
  });
});
