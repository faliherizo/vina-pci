import { describe, expect, it } from "vitest";
import { versOrigineReprise } from "./mappeurOrigineReprise";

describe("versOrigineReprise", () => {
  it("rend l'origine reçue, un champ absent devenant null (ST-54)", () => {
    // Act
    const origine = versOrigineReprise({ notes: "Notes", resultat: null });

    // Assert
    expect(origine).toEqual({ notes: "Notes", prelevementLe: null, resultat: null });
  });

  it("ne rend aucune origine pour un objet absent ou nul", () => {
    // Act
    const origines = [versOrigineReprise(undefined), versOrigineReprise(null)];

    // Assert
    expect(origines).toEqual([null, null]);
  });
});
