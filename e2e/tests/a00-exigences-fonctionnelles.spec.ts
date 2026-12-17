import { expect, test } from "../src/session";
import { criteresDeLAnnexe, criteresTechniques, ecartsDeLaMatrice, ecartsDuCatalogue, ecartsTechniques, exigencesDuCatalogue } from "../src/exigences";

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

/**
 * Catalogue de travail (02_exigences/01_exigences_fonctionnelles.md, EF-001 à EF-027 et EFT-001 à EFT-008) — chaque exigence a au
 * moins une spécification E2E qui la cite ; matrice : e2e/donnees/exigences-catalogue.json.
 */
test.describe("Catalogue de travail (EF, EFT) — matrice des exigences", () => {
  test("chaque exigence du catalogue est prouvée par une spécification qui la cite", () => {
    test.skip(test.info().project.name !== "largeur-1280", "contrôle de fichiers : une seule largeur");

    // Act
    const ecarts = ecartsDuCatalogue();

    // Assert
    expect(exigencesDuCatalogue().length).toBeGreaterThan(0);
    expect(ecarts).toEqual([]);
  });
});

/**
 * Annexe 7.00, section B — chaque critère technique, d'exploitation ou contractuel est montré par une spécification qui le cite ou
 * prouvé par une pièce du dépôt ; matrice : e2e/donnees/exigences-techniques.json (table des codes de la vidéo de démonstration).
 */
test.describe("Annexe 7.00 (B) — matrice des exigences techniques", () => {
  test("chaque critère technique est montré par une spécification qui le cite ou prouvé par une pièce du dépôt", () => {
    test.skip(test.info().project.name !== "largeur-1280", "contrôle de fichiers : une seule largeur");

    // Act
    const ecarts = ecartsTechniques();

    // Assert
    expect(criteresTechniques().length).toBeGreaterThan(0);
    expect(ecarts).toEqual([]);
  });
});
