import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { ADRESSE_API, jetonOperateur, jetonSujet, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { MT12A } from "../src/donnees";

const PLATEFORME = `${ADRESSE_API}/api/v1/plateforme`;
const ACCES = `${ADRESSE_API}/api/v1/acces`;
const operateur = () => ({ Authorization: `Bearer ${jetonOperateur(MT12A.operateur.sujet, MT12A.operateur.permissions)}` });
const administrateur = (tenant: string) => ({ Authorization: `Bearer ${jetonSujet(tenant, MT12A.locataire.administrateurInitial)}` });

async function creer(request: APIRequestContext, adresse: string, entetes: Record<string, string>, data: object): Promise<string> {
  const reponse = await request.post(adresse, { headers: entetes, data });
  expect(reponse.status(), await reponse.text()).toBe(201);
  return ((await reponse.json()) as { id: string }).id;
}

/**
 * Tenant inscrit pour ce seul test, dont le fournisseur d'identité est le répertoire fictif du bac à sable ; un compte doté d'un rôle de
 * lecture y est rattaché à l'« oid » de la conseillère fictive (Arrange par l'API). Rend le code du tenant (lien direct).
 */
async function tenantAvecFournisseur(request: APIRequestContext, estVisibleAuChoix = false): Promise<string> {
  const code = valeurUnique(MT12A.locataire.gabaritCode);
  const tenant = await creer(request, `${PLATEFORME}/locataires`, operateur(), { code, nom: MT12A.locataire.nom,
    languesActives: MT12A.locataire.languesActives, fuseauHoraire: MT12A.locataire.fuseauHoraire,
    administrateurInitial: MT12A.locataire.administrateurInitial });
  const tid = MT12A.repertoire.tid;
  const definition = await request.post(`${PLATEFORME}/locataires/${tenant}/fournisseur-identite`, { headers: operateur(), data: {
    emetteur: `${MT12A.bacASable.navigateur}/${tid}/v2.0`, adresseCles: `${MT12A.bacASable.api}/${tid}/discovery/v2.0/keys`,
    clientId: MT12A.repertoire.clientId, audience: MT12A.repertoire.audience, etendue: MT12A.repertoire.etendue, revendicationSujet: "oid",
    estActif: true, estVisibleAuChoix } });
  expect(definition.status(), await definition.text()).toBe(204);
  const role = await creer(request, `${ACCES}/roles`, administrateur(tenant), { code: valeurUnique(MT12A.role.gabaritCode), nom: MT12A.role.nom,
    permissions: MT12A.role.permissions });
  const compte = await creer(request, `${ACCES}/utilisateurs`, administrateur(tenant), { sujet: MT12A.rattachee.sujet,
    nomAffiche: MT12A.rattachee.nomAffiche });
  await creer(request, `${ACCES}/utilisateurs/${compte}/attributions`, administrateur(tenant), { roleId: role });
  await creer(request, `${ACCES}/utilisateurs/${compte}/identites`, administrateur(tenant), { sujetExterne: MT12A.rattachee.oid });
  return code;
}

/** Onglet sans session au premier chargement seulement : le retour du fournisseur ouvre ensuite la session. */
async function sansSession(page: Page): Promise<void> {
  await page.addInitScript(() => {
    if (sessionStorage.getItem("e2e.mt12a.vide") === null) {
      sessionStorage.setItem("e2e.mt12a.vide", "1");
      sessionStorage.setItem("pci.jeton-developpement", "");
    }
  });
}

/** Lien direct de l'organisation, puis choix du compte fictif sur la page du bac à sable. */
async function seConnecter(page: Page, code: string, compte: string): Promise<void> {
  await page.goto(`/connexion?organisation=${code}`);
  await page.getByRole("button", { name: MT12A.attendus.bouton }).click();
  await page.getByRole("button", { name: new RegExp(`^${compte}`, "u") }).click();
}

test.describe("MT-12 a — connexion par le fournisseur d'identité du tenant (bac à sable Entra ID)", () => {
  test.skip(({ viewport }) => (viewport?.width ?? 0) !== 1280, "tenant et fournisseur créés par test : une largeur suffit au parcours");

  test("la personne rattachée ouvre sa session et atteint le tableau de bord de son tenant (CA-1, CA-8)", async ({ page, request }) => {
    // Arrange
    const code = await tenantAvecFournisseur(request);
    await sansSession(page);
    await page.goto(`/connexion?organisation=${code}`);
    await expect(page.getByRole("heading", { level: 2, name: MT12A.locataire.nom })).toBeVisible();
    await verifierConformite(page);

    // Act
    await seConnecter(page, code, MT12A.rattachee.compte);

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: MT12A.attendus.accueil })).toBeVisible();
  });

  test("une personne authentifiée sans compte n'a accès à rien et l'apprend (CA-4)", async ({ page, request }) => {
    // Arrange
    const code = await tenantAvecFournisseur(request);
    await sansSession(page);

    // Act
    await seConnecter(page, code, MT12A.sansCompte.compte);

    // Assert
    await expect(page.getByRole("heading", { level: 2, name: MT12A.attendus.sansCompte })).toBeVisible();
    await verifierConformite(page);
  });

  test("un code d'organisation inconnu ne révèle rien (règle 7)", async ({ page }) => {
    // Arrange
    await sansSession(page);

    // Act
    await page.goto("/connexion?organisation=inconnue-e2e");

    // Assert
    await expect(page.getByRole("alert")).toContainText(MT12A.attendus.introuvable);
    await expect(page.getByRole("button", { name: MT12A.attendus.bouton })).toHaveCount(0);
  });

  test("une organisation rendue visible se choisit dans la liste, une masquée n'y figure pas (MT-12 b, CA-5, CA-6)", async ({ page, request }) => {
    // Arrange
    const visible = await tenantAvecFournisseur(request, true);
    const masquee = await tenantAvecFournisseur(request);
    await sansSession(page);
    await page.goto("/connexion");
    const liste = page.getByLabel(MT12A.attendus.liste, { exact: true });
    await expect(liste.locator(`option[value="${masquee}"]`)).toHaveCount(0);
    await verifierConformite(page);

    // Act
    await liste.selectOption(visible);
    await page.getByRole("button", { name: MT12A.attendus.continuer }).click();

    // Assert
    await expect(page).toHaveURL(new RegExp(`organisation=${visible}`, "u"));
    await expect(page.getByRole("button", { name: MT12A.attendus.bouton })).toBeVisible();
  });
});
