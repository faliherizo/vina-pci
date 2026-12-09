import { expect, test } from "../src/session";
import { criteresDeLAnnexe, ecartsDeLaMatrice } from "../src/exigences";

/**
 * Annexe 7.00, section A — chaque exigence fonctionnelle a au moins une spécification E2E qui la cite, et sa fiche de scénarios ;
 * matrice : e2e/donnees/exigences-fonctionnelles.json. Contrôle des fichiers, sans navigateur : une seule largeur suffit.
 */
test.describe("Annexe 7.00 (A) — matrice des exigences fonctionnelles", () => {
  test("chaque critère de l'annexe est prouvé par une spécification qui le cite", () => {
    test.skip(test.info().project.name !== "largeur-1280", "contrôle de fichiers : une seule largeur");

    // Act
    const ecarts = ecartsDeLaMatrice();

    // Assert
    expect(criteresDeLAnnexe().length).toBeGreaterThan(0);
    expect(ecarts).toEqual([]);
  });
});
