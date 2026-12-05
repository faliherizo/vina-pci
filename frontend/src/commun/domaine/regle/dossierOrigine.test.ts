import { describe, expect, it } from "vitest";
import { estDossierAbsorbe, referenceDossier } from "./dossierOrigine";

describe("dossierOrigine (ST-38 b)", () => {
  it("reconnaît une donnée venue d'un dossier absorbé", () => {
    // Act
    const estAbsorbe = estDossierAbsorbe("survivant", "absorbe");

    // Assert
    expect(estAbsorbe).toBe(true);
  });

  it("reconnaît une donnée du dossier consulté", () => {
    // Act
    const estAbsorbe = estDossierAbsorbe("survivant", "survivant");

    // Assert
    expect(estAbsorbe).toBe(false);
  });

  it("abrège l'identifiant technique en référence courte", () => {
    // Act
    const reference = referenceDossier("0f3c2b1a-0000-4000-8000-00000000d3a0");

    // Assert
    expect(reference).toBe("0F3C2B1A");
  });
});
