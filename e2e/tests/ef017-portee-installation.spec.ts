// Annexe 7.00, critères prouvés ici : A.4.5 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  attribuerRole, catalogueFixe, creerPatient, creerRole, declarerCas, designerProgrammes, inscrireUtilisateur, installationFixe,
  jetonSujet, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { EF017, ST02, ST03 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.2

const CLE_JETON = "pci.jeton-developpement";

interface Preparation { readonly patient: string; readonly gatineau: string }

/** Deux installations fixes, un patient fictif et un cas déclaré dans chacune (Arrange par l'API). */
async function preparer(request: APIRequestContext): Promise<Preparation> {
  const hull = await installationFixe(request, EF017.tenant, { ...EF017.installations.hull, unites: [] });
  const gatineau = await installationFixe(request, EF017.tenant, { ...EF017.installations.gatineau, unites: [] });
  const programmes = await catalogueFixe(request, EF017.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: EF017.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, EF017.tenant, programmes);
  const patient = (await creerPatient(request, EF017.tenant, EF017.patient)).id;
  for (const installation of [hull, gatineau]) {
    await declarerCas(request, EF017.tenant, { patientId: patient, programmeId: programme, installationId: installation, debut: EF017.debutCas });
  }
  return { patient, gatineau };
}

/** Utilisatrice nouvelle dont le rôle de lecture des cas ne vaut qu'à Gatineau ; rend son sujet. */
async function conseillereLimitee(request: APIRequestContext, gatineau: string): Promise<string> {
  const role = await creerRole(request, EF017.tenant, { ...EF017.role, code: valeurUnique(EF017.role.gabaritCode) });
  const sujet = valeurUnique(EF017.utilisatrice.gabaritSujet);
  const utilisatrice = await inscrireUtilisateur(request, EF017.tenant, { sujet, nomAffiche: `${EF017.utilisatrice.nomAffiche} ${sujet}` });
  await attribuerRole(request, EF017.tenant, utilisatrice, { roleId: role, installationId: gatineau });
  return sujet;
}

/**
 * La fiche charge ses sept sections en parallèle ; sous la charge des tirs parallèles, la section des cas peut dépasser le délai par
 * défaut de 5 s : son chargement est attendu explicitement avant d'en lire le contenu.
 */
async function sectionDesCasChargee(page: Page): Promise<void> {
  await expect(page.getByRole("region", { name: EF017.attendus.tableau }).getByRole("status")).toHaveCount(0, { timeout: 20_000 });
}

/** Cas présentés par la fiche du patient, lus par la même API que le registre et filtrés par la portée de l'utilisateur. */
function casDuPatient(page: Page) {
  return page.getByRole("table", { name: EF017.attendus.tableau }).getByRole("row").filter({ has: page.getByRole("cell") });
}

/**
 * EF-017 — la consultation régionale est réservée aux utilisateurs autorisés : une portée d'installation limite les cas présentés
 * (permissions résolues côté serveur, MT-07) ; scénarios : e2e/scenarios/ef017-portee-installation.md.
 */
test.describe("EF-017 — portée d'installation", () => {
  test("une conseillère limitée à Gatineau ne voit que le cas de Gatineau", async ({ page, request }) => {
    // Parcours long (installations, cas, rôle, utilisatrice, attribution, fiche complète, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const { patient, gatineau } = await preparer(request);
    const sujet = await conseillereLimitee(request, gatineau);
    await page.addInitScript(([cle, valeur]) => {
      sessionStorage.setItem(cle, valeur);
    }, [CLE_JETON, jetonSujet(EF017.tenant, sujet)] as const);

    // Act
    await page.goto(`/patients/${patient}`);

    // Assert
    await sectionDesCasChargee(page);
    await expect(casDuPatient(page)).toHaveCount(1);
    await expect(casDuPatient(page).getByRole("cell", { name: EF017.installations.gatineau.code, exact: true })).toBeVisible();
    await verifierConformite(page);
  });

  test("l'administratrice régionale voit les cas des deux installations", async ({ page, request }) => {
    // Parcours long (installations, cas, fiche complète) : délai triplé.
    test.slow();

    // Arrange
    const { patient } = await preparer(request);

    // Act
    await page.goto(`/patients/${patient}`);

    // Assert
    await sectionDesCasChargee(page);
    await expect(casDuPatient(page)).toHaveCount(2);
    for (const installation of [EF017.installations.hull, EF017.installations.gatineau]) {
      await expect(casDuPatient(page).getByRole("cell", { name: installation.code, exact: true })).toBeVisible();
    }
  });
});
