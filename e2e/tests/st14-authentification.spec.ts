import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { ST14 } from "../src/donnees";

/** Un des libellés (français ou anglais : la page du fournisseur suit la langue du navigateur). */
function unDe(libelles: readonly string[]): RegExp {
  return new RegExp(libelles.map((libelle) => libelle.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")).join("|"));
}

/** Ouvre la page de connexion du fournisseur d'identité depuis la plateforme. */
async function ouvrirLaPageDuFournisseur(page: Page): Promise<void> {
  await page.goto("/connexion");
  await page.getByRole("button", { name: ST14.attendus.bouton }).click();
}

/** Onglet sans session au premier chargement seulement : le retour du fournisseur peut ensuite ouvrir la session. */
async function sansSession(page: Page): Promise<void> {
  await page.addInitScript(() => {
    if (sessionStorage.getItem("e2e.st14.vide") === null) {
      sessionStorage.setItem("e2e.st14.vide", "1");
      sessionStorage.setItem("pci.jeton-developpement", "");
    }
  });
}

/** Passe par la page de connexion du fournisseur d'identité (Keycloak) avec cet identifiant et ce mot de passe de l'annuaire. */
async function seConnecter(page: Page, compte: { readonly identifiant: string; readonly motDePasse: string }): Promise<void> {
  await ouvrirLaPageDuFournisseur(page);
  await page.locator(ST14.fournisseur.champIdentifiant).fill(compte.identifiant);
  await page.locator(ST14.fournisseur.champMotDePasse).fill(compte.motDePasse);
  await page.locator(ST14.fournisseur.boutonConnexion).click();
}

test.describe("ST-14 — connexion par le compte de l'organisation (annuaire LDAP fédéré)", () => {
  test("une utilisatrice de l'annuaire ouvre sa session et atteint le tableau de bord de son tenant (CA-1, CA-3)", async ({ page }) => {
    // Arrange
    await sansSession(page);
    await page.goto("/connexion");
    await expect(page.getByRole("button", { name: ST14.attendus.bouton })).toBeVisible();
    await verifierConformite(page);

    // Act
    await seConnecter(page, ST14.utilisatrice);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST14.attendus.accueil })).toBeVisible();
    await verifierConformite(page);
  });

  test("un mauvais mot de passe n'ouvre aucune session (CA-2)", async ({ page }) => {
    // Arrange
    await sansSession(page);

    // Act
    await seConnecter(page, ST14.refus);

    // Assert
    await expect(page.locator(ST14.fournisseur.erreur)).toBeVisible();
    await expect(page).toHaveURL(/\/oidc\//);
  });
});

test.describe("ST-55 — défi anti-robot de la page de connexion (B.10.19, ADR 0055)", () => {
  test("le défi se résout sans aucune action et s'annonce dans une zone d'état (CA-1, CA-5 ; WCAG 2.2, 3.3.8)", async ({ page }) => {
    // Arrange
    await sansSession(page);

    // Act
    await ouvrirLaPageDuFournisseur(page);

    // Assert
    await expect(page.locator(ST14.defi.etat)).toHaveAttribute("role", "status");
    await expect(page.locator(ST14.defi.etat)).toHaveText(unDe(ST14.defi.termine));
    await expect(page.locator(ST14.defi.champReponse)).toHaveValue(/^\d+$/);
    const analyse = await new AxeBuilder({ page }).include(ST14.defi.formulaire)
      .withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"]).analyze();
    expect(analyse.violations.map((violation) => `${violation.id} : ${violation.help}`)).toEqual([]);
  });

  test("une soumission forgée sans réponse au défi est refusée, même avec le bon mot de passe (CA-3)", async ({ page }) => {
    // Arrange
    await sansSession(page);
    await ouvrirLaPageDuFournisseur(page);
    await page.locator(ST14.fournisseur.champIdentifiant).fill(ST14.utilisatrice.identifiant);
    await page.locator(ST14.fournisseur.champMotDePasse).fill(ST14.utilisatrice.motDePasse);

    // Act
    await page.locator(ST14.defi.champReponse).evaluate((champ: HTMLInputElement) => {
      champ.value = "";
      HTMLFormElement.prototype.submit.call(champ.form);
    });

    // Assert
    await expect(page.locator(ST14.defi.alerte)).toHaveText(unDe(ST14.defi.refusSansReponse));
    await expect(page).toHaveURL(/\/oidc\//);
    await expect(page.locator(ST14.defi.etat)).toHaveText(unDe(ST14.defi.termine));
  });
});
