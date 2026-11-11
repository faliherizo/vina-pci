import { describe, expect, it } from "vitest";
import { peutEtreRetiree, type ValeurCatalogue } from "./Catalogue";

const EN_VIGUEUR: ValeurCatalogue = {
  id: "v", catalogueId: "c", code: "SARM", libelles: { "fr-CA": "SARM" }, ordre: 0, effetDu: "2020-01-01", effetAu: null,
  estEnVigueur: true,
};

describe("Catalogue", () => {
  it("permet de retirer une valeur jamais retirée", () => {
    // Act
    const resultat = peutEtreRetiree(EN_VIGUEUR);

    // Assert
    expect(resultat).toBe(true);
  });

  it("ne retire pas deux fois une valeur", () => {
    // Act
    const resultat = peutEtreRetiree({ ...EN_VIGUEUR, effetAu: "2026-01-01" });

    // Assert
    expect(resultat).toBe(false);
  });
});
