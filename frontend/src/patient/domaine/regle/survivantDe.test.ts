import { describe, expect, it } from "vitest";
import type { FusionDossiers } from "../modele/Patient";
import { survivantDe } from "./survivantDe";

function fusion(active: boolean): FusionDossiers {
  return { id: "f-1", survivantId: "p-1", absorbeId: "p-2", origine: "ADT A40 M1", appliqueeLe: "2026-11-02T13:31:00Z", active, defusion: null };
}

describe("survivantDe", () => {
  it("désigne le survivant d'un dossier absorbé par une fusion active", () => {
    // Act
    const survivant = survivantDe("p-2", [fusion(true)]);

    // Assert
    expect(survivant).toBe("p-1");
  });

  it("ne désigne rien pour le survivant lui-même", () => {
    // Act
    const survivant = survivantDe("p-1", [fusion(true)]);

    // Assert
    expect(survivant).toBeNull();
  });

  it("ne désigne rien après une défusion", () => {
    // Act
    const survivant = survivantDe("p-2", [fusion(false)]);

    // Assert
    expect(survivant).toBeNull();
  });
});
