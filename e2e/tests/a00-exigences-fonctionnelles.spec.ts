import { expect, test } from "../src/session";
import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { DOSSIER_FICHES, ecartsDesCasDeTests, fichesAttendues } from "../src/casDeTests";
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
 * Section A — une fiche de cas de tests par critère (e2e/cas-de-tests/A.x.y.md), générée depuis donnees/cas-de-tests-a.json : chaque
 * fonctionnalité vérifiée renvoie à un cas, chaque cas à un test Playwright qui existe et dont les données viennent d'un JSON.
 */
test.describe("Annexe 7.00 (A) — fiches de cas de tests par critère", () => {
  test("chaque cas cite un test existant, nourri d'un jeu de données JSON, et couvre les spécifications de la matrice", () => {
    test.skip(test.info().project.name !== "largeur-1280", "contrôle de fichiers : une seule largeur");

    // Act
    const ecarts = ecartsDesCasDeTests();

    // Assert
    expect(ecarts).toEqual([]);
  });

  test("chaque critère a sa fiche, à jour de sa source (npm run cas-de-tests)", () => {
    test.skip(test.info().project.name !== "largeur-1280", "contrôle de fichiers : une seule largeur");

    // Arrange
    const attendues = fichesAttendues();

    // Act
    const presentes = new Map(readdirSync(DOSSIER_FICHES).map((nom) => [nom, readFileSync(join(DOSSIER_FICHES, nom), "utf8")]));

    // Assert
    expect([...presentes.keys()].sort()).toEqual([...attendues.keys()].sort());
    expect([...attendues].filter(([nom, contenu]) => presentes.get(nom) !== contenu).map(([nom]) => nom)).toEqual([]);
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
