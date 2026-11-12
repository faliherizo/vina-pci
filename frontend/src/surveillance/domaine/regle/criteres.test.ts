import { describe, expect, it } from "vitest";
import type { Definition } from "../modele/Surveillance";
import { brouillon, composerCriteres, versionPubliee } from "./criteres";

const publiee = { numero: 1, criteres: [], auteur: "a", effetDu: "2026-01-01", approbateur: "b" };
const DEFINITION: Definition = { id: "d", code: "sarm", libelles: { "fr-CA": "SARM" }, programmeId: "p", versions: [publiee] };

describe("criteres", () => {
  it("compose un critère par famille renseignée", () => {
    // Act
    const criteres = composerCriteres(["o-sarm"], ["s-bc"], " 48 ");

    // Assert
    expect(criteres).toEqual([{ type: "ORGANISME", valeurs: ["o-sarm"], heures: null },
      { type: "SPECIMEN", valeurs: ["s-bc"], heures: null }, { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }]);
  });

  it("ne compose aucun critère sans saisie", () => {
    // Act
    const criteres = composerCriteres([], [], "  ");

    // Assert
    expect(criteres).toEqual([]);
  });

  it("distingue la version publiée du brouillon", () => {
    // Arrange
    const avecBrouillon: Definition = { ...DEFINITION, versions: [publiee, { ...publiee, numero: 2, effetDu: null, approbateur: null }] };

    // Act
    const enCours = brouillon(avecBrouillon);

    // Assert
    expect(enCours?.numero).toBe(2);
    expect(versionPubliee(avecBrouillon)?.numero).toBe(1);
    expect(brouillon(DEFINITION)).toBeUndefined();
    expect(versionPubliee({ ...DEFINITION, versions: [] })).toBeUndefined();
  });

  it("compose un critère d'exposition avec ses deux délais (ST-03 bis)", () => {
    // Act
    const criteres = composerCriteres([], [], "", { types: ["x-vent"], heures: "48", heuresRetrait: "24" });

    // Assert
    expect(criteres).toEqual([{ type: "EXPOSITION", valeurs: ["x-vent"], heures: 48, heuresRetrait: 24 }]);
  });
});
