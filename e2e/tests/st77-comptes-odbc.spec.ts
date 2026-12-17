import { expect, test, type Page } from "../src/session";
import { valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST77 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.2.5

const { libelles, attendus } = ST77;

/** Chargement de la liste ou validation du champ : l'API d'un premier passage à froid dépasse le délai par défaut de 5 s. */
const DELAI = { timeout: 20_000 };

/** Ouvre l'écran des comptes ODBC ; rend vrai si l'installation offre ce geste de création (modes de pci.extraction.odbc.modes). */
async function ouvrirEcran(page: Page, geste: string): Promise<boolean> {
  await page.goto(ST77.ecran);
  await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
  await expect(page.getByRole("button", { name: libelles.creer }).or(page.getByRole("button", { name: libelles.rattacher })).first())
    .toBeVisible(DELAI);
  return page.getByRole("button", { name: geste }).isVisible();
}

/**
 * ST-77 (et ST-74) — comptes ODBC : le compte à mot de passe est créé, affiché avec son mode, puis révoqué par un nom transmis dans le
 * corps de la requête, jamais dans l'URL ; le rattachement Entra ID, quand l'installation l'offre, valide l'identité sur son champ et
 * relaie le refus du serveur. Chaque état (liste, modales ouvertes, en erreur, identifiants remis) est contrôlé : axe-core,
 * débordement, cibles et chevauchements.
 */
test.describe("ST-77 — comptes ODBC, mot de passe et identité Entra ID", () => {
  test("un compte à mot de passe est créé, affiché avec son mode, puis révoqué sans son nom dans l'URL", async ({ page }) => {
    // Quatre contrôles de conformité : délai triplé.
    test.slow();

    // Arrange
    test.skip(!(await ouvrirEcran(page, libelles.creer)), "l'installation n'offre pas le mode MOT_DE_PASSE");
    const libelle = valeurUnique(ST77.gabaritLibelle);
    await verifierConformite(page);
    await page.getByRole("button", { name: libelles.creer }).click();
    const creation = page.getByRole("dialog", { name: attendus.modaleCreation });
    await verifierConformite(page);
    await creation.getByLabel(libelles.libelle).fill(libelle);
    await creation.getByRole("button", { name: libelles.creerLeCompte }).click();
    await expect(creation.getByRole("status")).toContainText(attendus.avertissementMotDePasse);
    await verifierConformite(page);
    await creation.getByRole("button", { name: libelles.fermer }).click();
    const ligne = page.getByRole("row").filter({ has: page.getByRole("rowheader", { name: libelle }) });
    await expect(ligne.getByRole("cell", { name: attendus.modeMotDePasse, exact: true })).toBeVisible();
    await ligne.getByRole("button", { name: libelles.revoquer.replace("{libelle}", libelle) }).click();
    const revocation = page.getByRole("dialog", { name: attendus.modaleRevocation });
    await verifierConformite(page);
    const nom = await ligne.getByRole("cell").first().textContent();

    // Act
    const [requete] = await Promise.all([page.waitForRequest((demande) => demande.url().endsWith("/comptes-odbc/revocation")),
      revocation.getByRole("button", { name: libelles.confirmerRevocation }).click()]);

    // Assert
    await expect(page.getByRole("rowheader", { name: libelle })).toHaveCount(0);
    expect(requete.postDataJSON()).toEqual({ nom });
    expect(requete.url()).not.toContain(nom ?? "");
  });

  test("le rattachement Entra ID valide l'identité sur son champ et relaie le refus du serveur", async ({ page }) => {
    // Trois contrôles de conformité : délai triplé.
    test.slow();

    // Arrange
    test.skip(!(await ouvrirEcran(page, libelles.rattacher)), "l'installation n'offre pas le mode ENTRA (Azure SQL seulement)");
    await page.getByRole("button", { name: libelles.rattacher }).click();
    const modale = page.getByRole("dialog", { name: attendus.modaleRattachement });
    await verifierConformite(page);
    await modale.getByLabel(libelles.identite).fill(ST77.identiteHorsMotif);
    await modale.getByLabel(libelles.libelle).fill(valeurUnique(ST77.gabaritLibelle));
    await modale.getByRole("button", { name: libelles.rattacherIdentite }).click();
    await expect(modale.getByLabel(libelles.identite)).toHaveAttribute("aria-invalid", "true", DELAI);
    await verifierConformite(page);
    await modale.getByLabel(libelles.identite).fill(valeurUnique(ST77.gabaritIdentite));

    // Act
    await modale.getByRole("button", { name: libelles.rattacherIdentite }).click();

    // Assert
    await expect(modale.getByText(attendus.identiteInconnue)).toBeVisible();
    await verifierConformite(page);
  });
});
