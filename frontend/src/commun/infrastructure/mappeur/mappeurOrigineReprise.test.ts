import { describe, expect, it } from "vitest";
import { versOrigineReprise } from "./mappeurOrigineReprise";

describe("versOrigineReprise", () => {
  it("rend l'origine reçue, un champ absent devenant null (ST-54)", () => {
    // Act
    const origine = versOrigineReprise({ notes: "Notes", resultat: null });

    // Assert
    expect(origine).toEqual({ notes: "Notes", prelevementLe: null, resultat: null });
  });

  it("rend le prélèvement reçu, sans notes (ST-54)", () => {
    // Arrange
    const dto = { prelevementLe: "2025-03-10", resultat: "POSITIF" };

    // Act
    const origine = versOrigineReprise(dto);

    // Assert
    expect(origine).toEqual({ notes: null, prelevementLe: "2025-03-10", resultat: "POSITIF" });
  });

  it("ne rend aucune origine pour un objet absent ou nul", () => {
    // Act
    const origines = [versOrigineReprise(undefined), versOrigineReprise(null)];

    // Assert
    expect(origines).toEqual([null, null]);
  });
});
