// Annexe 7.00, critères prouvés ici : A.1.2.4, A.1.2.5, A.1.2.6, A.1.2.8, A.1.2.9 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EFT-005 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type Page } from "../src/session";
import { casDuPatient } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { A51, type ProgrammeSpin } from "../src/donnees";
import { admettreEtTransmettre, definitionDuProgramme as definition, organismeConnu } from "../src/surveillance";

/**
 * La fiche charge ses sept sections en parallèle ; sous la charge des tirs parallèles, la section des cas peut dépasser le délai par
 * défaut de 5 s : son chargement est attendu explicitement avant d'en lire le contenu.
 */
async function sectionDesCasChargee(page: Page): Promise<void> {
  await expect(page.getByRole("region", { name: A51.attendus.tableau }).getByRole("status")).toHaveCount(0, { timeout: 20_000 });
}

/** Cas de surveillance présentés par la fiche du patient (seuls les siens : le registre, partagé par les tirs parallèles, pagine). */
function casDeLaFiche(page: Page) {
  return page.getByRole("table", { name: A51.attendus.tableau }).getByRole("row").filter({ has: page.getByRole("cell") });
}

/**
 * A.1.2.x, A.1.6, A.5.1, A.6.2 — surveillance automatisée de chaque programme SI-SPIN, d'un résultat textuel et d'un pathogène
 * émergent ; seul un résultat conforme crée un cas ; scénarios : e2e/scenarios/a51-surveillance-programmes.md.
 */
test.describe("A.1.2 / A.5.1 — surveillance automatisée par programme", () => {
  for (const programme of A51.programmes) {
    test(`${programme.cas} : un résultat conforme fait naître un cas candidat du programme`, async ({ page, request }, infos) => {
      // Parcours long (catalogues, définition, ADT et ORU, fiche complète, contrôle axe-core) : délai triplé.
      test.slow();

      // Arrange
      const id = await definition(request, programme, `${programme.cle}-${infos.project.name}`);

      // Act
      const patient = await admettreEtTransmettre(request, programme, programme.observation.valeur);

      // Assert
      expect(await casDuPatient(request, A51.tenant, { patient, definition: id })).toHaveLength(1);
      await page.goto(`/patients/${patient}`);
    await sectionDesCasChargee(page);
      await expect(casDeLaFiche(page).first()).toContainText(programme.programme.code);
      await verifierConformite(page);
    });
  }

  test(`${A51.nonConforme.cas} : aucun cas n'est créé`, async ({ page, request }, infos) => {
    // Parcours long (catalogues, définition, ADT et ORU, fiche complète) : délai triplé.
    test.slow();

    // Arrange
    const [sarm, erv] = A51.programmes as [ProgrammeSpin, ProgrammeSpin];
    const id = await definition(request, sarm, `${A51.nonConforme.cle}-${infos.project.name}`);
    await organismeConnu(request, erv.organisme);

    // Act
    const patient = await admettreEtTransmettre(request, sarm, A51.nonConforme.valeur);

    // Assert
    expect(await casDuPatient(request, A51.tenant, { patient, definition: id })).toHaveLength(0);
    await page.goto(`/patients/${patient}`);
    await sectionDesCasChargee(page);
    await expect(page.getByText(A51.attendus.aucun)).toBeVisible();
  });
});
