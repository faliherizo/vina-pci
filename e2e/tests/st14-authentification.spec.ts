import AxeBuilder from "@axe-core/playwright";
import { expect, test, type Page } from "../src/session";
import { verifierConformite } from "../src/conformite";
import { ST14 } from "../src/donnees";
import { codeFaux, codeTotp, oublierSecondFacteur } from "../src/secondFacteur";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.8.1, B.8.3, B.8.5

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

/** Axe-core (WCAG 2.2 AA) limité à un formulaire de la page du fournisseur d'identité. */
async function violationsDu(page: Page, formulaire: string): Promise<string[]> {
  const analyse = await new AxeBuilder({ page }).include(formulaire).withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"]).analyze();
  return analyse.violations.map((violation) => `${violation.id} : ${violation.help}`);
}

/** Première connexion (ST-73) : mot de passe, puis enrôlement du second facteur avec le secret publié par la page de Keycloak. */
async function premiereConnexion(page: Page): Promise<string> {
  await seConnecter(page, ST14.utilisatrice);
  const secret = await page.locator(ST14.secondFacteur.enrolement.secret).inputValue();
  await page.locator(ST14.secondFacteur.enrolement.champCode).fill(codeTotp(secret, new Date()));
  await page.locator(ST14.secondFacteur.enrolement.champCode).press("Enter");
  return secret;
}

/** Onglet neuf, sans session de la plateforme ni du fournisseur : la connexion suivante redemande mot de passe et code. */
async function nouvelOnglet(page: Page): Promise<Page> {
  await page.getByRole("heading", { level: 1, name: ST14.attendus.accueil }).waitFor();
  await page.context().clearCookies();
  return page.context().newPage();
}

test.describe("ST-14 et ST-73 — connexion par le compte de l'organisation, second facteur exigé (annuaire LDAP fédéré)", () => {
  // Un seul compte de l'annuaire, dont le second facteur est remis à zéro : une largeur, tests à la file.
  test.describe.configure({ mode: "serial" });

  test.beforeEach(async ({ request }, infos) => {
    test.skip(infos.project.name !== ST14.secondFacteur.projet, "compte unique de l'annuaire : une seule largeur");
    await oublierSecondFacteur(request, ST14.administrationOidc, ST14.utilisatrice.identifiant);
  });

  test("à la première connexion, l'utilisatrice enrôle son application d'authentification et atteint le tableau de bord (ST-14 CA-1, CA-3 ; ST-73 CA-2)", async ({ page }) => {
    // Arrange
    await sansSession(page);
    await page.goto("/connexion");
    await expect(page.getByRole("button", { name: ST14.attendus.bouton })).toBeVisible();
    await verifierConformite(page);

    // Act
    await premiereConnexion(page);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST14.attendus.accueil })).toBeVisible();
    await verifierConformite(page);
  });

  test("un compte sans second facteur reçoit la page d'enrôlement, conforme (ST-73 CA-2, CA-5)", async ({ page }) => {
    // Arrange
    await sansSession(page);

    // Act
    await seConnecter(page, ST14.utilisatrice);

    // Assert
    await expect(page.locator(ST14.secondFacteur.enrolement.formulaire)).toBeVisible();
    await expect(page.locator(ST14.secondFacteur.enrolement.secret)).toHaveValue(/\S+/);
    expect(await violationsDu(page, ST14.secondFacteur.enrolement.formulaire)).toEqual([]);
  });

  test("les connexions suivantes exigent le code à usage unique après le mot de passe (ST-73 CA-1, CA-3)", async ({ page }) => {
    // Arrange
    await sansSession(page);
    const secret = await premiereConnexion(page);
    const onglet = await nouvelOnglet(page);
    await seConnecter(onglet, ST14.utilisatrice);
    await onglet.locator(ST14.secondFacteur.connexion.formulaire).waitFor();

    // Act
    await onglet.locator(ST14.secondFacteur.connexion.champCode).fill(codeTotp(secret, new Date(), 1));
    await onglet.locator(ST14.secondFacteur.connexion.champCode).press("Enter");

    // Assert
    await expect(onglet.getByRole("heading", { level: 1, name: ST14.attendus.accueil })).toBeVisible();
  });

  test("un code faux n'ouvre aucune session et le formulaire du code reste conforme (ST-73 CA-2, CA-5)", async ({ page }) => {
    // Arrange
    await sansSession(page);
    const secret = await premiereConnexion(page);
    const onglet = await nouvelOnglet(page);
    await seConnecter(onglet, ST14.utilisatrice);
    const faux = codeFaux(secret, new Date());

    // Act
    await onglet.locator(ST14.secondFacteur.connexion.champCode).fill(faux);
    await onglet.locator(ST14.secondFacteur.connexion.champCode).press("Enter");

    // Assert
    await expect(onglet.locator(ST14.secondFacteur.connexion.formulaire)).toBeVisible();
    await expect(onglet).toHaveURL(/\/oidc\//);
    expect(await violationsDu(onglet, ST14.secondFacteur.connexion.formulaire)).toEqual([]);
  });
});

test.describe("ST-14 — refus du mot de passe", () => {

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
