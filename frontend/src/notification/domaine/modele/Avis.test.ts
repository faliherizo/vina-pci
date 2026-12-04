import { describe, expect, it } from "vitest";
import { compteurAffiche } from "./Avis";

describe("compteurAffiche", () => {
  it("affiche le nombre exact jusqu'à 99", () => {
    // Act
    const affiche = compteurAffiche(99);

    // Assert
    expect(affiche).toBe("99");
  });

  it("plafonne l'affichage à 99+", () => {
    // Act
    const affiche = compteurAffiche(100);

    // Assert
    expect(affiche).toBe("99+");
  });
});
