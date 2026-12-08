import { expect, test, type APIRequestContext } from "../src/session";
import { casDuPatient, definitionDuCode, definitionRedigee, jetonSujet, publierDefinition } from "../src/api";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { A51, EF019 } from "../src/donnees";
import { admettreEtTransmettre, referencesDuProgramme } from "../src/surveillance";

type Gabarit = (typeof EF019.definitions)[keyof typeof EF019.definitions];

/** Définition fixe du projet sur l'organisme dédié, version 1 en brouillon (créée au premier tir) ; rend son code et son identifiant. */
async function definitionDuProjet(request: APIRequestContext, gabarit: Gabarit, projet: string) {
  const code = `${gabarit.prefixeCode}${projet}`;
  const existante = await definitionDuCode(request, EF019.tenant, code);
  if (existante !== undefined) return { code, id: existante, estNouvelle: false };
  const references = await referencesDuProgramme(request, EF019.programme);
  const id = await definitionRedigee(request, EF019.tenant, { code, libelle: gabarit.libelle, ...references, heures: A51.heuresDelai });
  return { code, id, estNouvelle: true };
}

/** Définition fixe du projet publiée une fois par une autre personne, pour la date d'effet future du jeu ; rend son code et son id. */
async function definitionFuture(request: APIRequestContext, projet: string): Promise<{ readonly code: string; readonly id: string }> {
  const { code, id, estNouvelle } = await definitionDuProjet(request, EF019.definitions.future, projet);
  if (estNouvelle) {
    const publication = await publierDefinition(request, jetonSujet(EF019.tenant, A51.approbateur), id, EF019.effetFutur);
    expect(publication.status(), "publication à date d'effet future").toBe(200);
  }
  return { code, id };
}

/**
 * EF-019, EFT-004, A.3.5 — règles de surveillance configurables et évolutives : une version se teste avant sa publication, et une
 * version publiée pour une date future n'agit pas avant cette date (son entrée en vigueur à la date : BDD `01-surveillance`) ;
 * scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-019 — règle simulée avant publication, date d'effet future", () => {
  test("un brouillon se simule dans sa modale sur les résultats reçus, sans créer de cas (EFT-004)", async ({ page, request }, infos) => {
    // Parcours long (catalogues, définition, ADT et ORU, deux contrôles axe-core) : délai triplé.
    test.slow();

    // Arrange
    await referencesDuProgramme(request, EF019.programme);
    const { code, id } = await definitionDuProjet(request, EF019.definitions.brouillon, infos.project.name);
    const patient = await admettreEtTransmettre(request, EF019.programme, EF019.programme.observation.valeur);
    await page.goto("/administration/surveillance");
    await filtrerListe(page, code);
    await page.getByRole("button", { name: `Simuler ${code}` }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Nombre de jours de résultats").fill(EF019.simulation.jours);

    // Act
    await modale.getByRole("button", { name: "Lancer la simulation" }).click();

    // Assert
    await expect(modale.getByRole("status")).toHaveText(EF019.attendus.resultatSimulation);
    expect(await casDuPatient(request, EF019.tenant, { patient, definition: id })).toEqual([]);
    await verifierConformite(page);
  });

  test("une version publiée pour une date future n'agit pas sur le résultat reçu avant cette date (A.3.5)", async ({ page, request }, infos) => {
    // Parcours long (catalogues, définition, ADT et ORU, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    await referencesDuProgramme(request, EF019.programme);
    const { code, id } = await definitionFuture(request, infos.project.name);

    // Act
    const patient = await admettreEtTransmettre(request, EF019.programme, EF019.programme.observation.valeur);

    // Assert
    expect(await casDuPatient(request, EF019.tenant, { patient, definition: id })).toEqual([]);
    await page.goto("/administration/surveillance");
    await filtrerListe(page, code);
    await expect(page.getByRole("row").filter({ hasText: code }).getByRole("cell", { name: EF019.attendus.publiee })).toBeVisible();
    await verifierConformite(page);
  });
});
