// Catalogue de travail, exigences prouvées ici : EFT-002 (matrice e2e/donnees/exigences-catalogue.json).
import { CLE_JETON, expect, test, type Browser, type Page, type TestInfo } from "../src/session";
import { creerPatientAuNam, nomUnique, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { EFT006 } from "../src/donnees";

/** Onglet sans session, mêmes adresse et largeur que le projet en cours : la connexion se fait par la page /connexion. */
async function visiteur(navigateur: Browser, info: TestInfo): Promise<Page> {
  const { baseURL, viewport } = info.project.use;
  const contexte = await navigateur.newContext({ ...(baseURL === undefined ? {} : { baseURL }), ...(viewport === undefined ? {} : { viewport }) });
  const page = await contexte.newPage();
  // Session de l'onglet marquée fermée au premier document : le jeton initial du serveur Vite ne la rouvre pas, quelle que soit son
  // ancienneté ; la session ouverte ensuite par /connexion n'est pas effacée.
  await page.addInitScript((cle) => {
    if (sessionStorage.getItem(cle) === null) sessionStorage.setItem(cle, "");
  }, CLE_JETON);
  return page;
}

/** Connexion par un profil de démonstration, puis recherche du patient par son nom et sa date de naissance (écran Patients). */
async function connecterEtChercher(page: Page, profil: string, nom: string): Promise<void> {
  await page.goto("/patients");
  await page.getByRole("button", { name: profil }).click();
  await expect(page.getByRole("heading", { level: 1, name: EFT006.attendus.titrePatients })).toBeVisible();
  await page.getByLabel("Nom de famille (complet)").fill(nom);
  await page.getByLabel("Date de naissance").fill(EFT006.patient.dateNaissance);
}

/**
 * EFT-006 / EFT-001 — un même utilisateur (sujet « developpeur-local ») affecté à deux organisations : le patient créé dans
 * l'organisation de démonstration y est trouvé, et reste introuvable depuis l'organisation voisine.
 */
test.describe("EFT-006 — un utilisateur, deux tenants", () => {
  test("le patient de l'organisation de démonstration est introuvable depuis l'organisation voisine", async ({ browser, request }, info) => {
    // Arrange
    const nom = nomUnique(EFT006.patient.gabaritNom);
    await creerPatientAuNam(request, EFT006.tenant, { nom, prenom: EFT006.patient.prenom, dateNaissance: EFT006.patient.dateNaissance,
      nam: valeurUnique(EFT006.patient.gabaritNam) });
    const page = await visiteur(browser, info);
    await connecterEtChercher(page, EFT006.profils.voisine, nom);

    // Act
    await page.getByRole("button", { name: "Rechercher", exact: true }).click();

    // Assert
    await expect(page.getByText(EFT006.attendus.aucun)).toBeVisible();
    await verifierConformite(page);
    await page.context().close();
  });

  test("le même utilisateur retrouve le patient dans l'organisation de démonstration", async ({ browser, request }, info) => {
    // Arrange
    const nom = nomUnique(EFT006.patient.gabaritNom);
    await creerPatientAuNam(request, EFT006.tenant, { nom, prenom: EFT006.patient.prenom, dateNaissance: EFT006.patient.dateNaissance,
      nam: valeurUnique(EFT006.patient.gabaritNam) });
    const page = await visiteur(browser, info);
    await connecterEtChercher(page, EFT006.profils.demonstration, nom);

    // Act
    await page.getByRole("button", { name: "Rechercher", exact: true }).click();

    // Assert
    await expect(page.getByRole("link", { name: nom })).toBeVisible();
    await page.context().close();
  });
});
