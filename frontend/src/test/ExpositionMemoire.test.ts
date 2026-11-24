import { describe, expect, it } from "vitest";
import { ExpositionMemoire } from "./ExpositionMemoire";

describe("ExpositionMemoire (doublure, mêmes refus que l'API)", () => {
  it("ne retire que l'exposition visée", async () => {
    // Arrange
    const memoire = new ExpositionMemoire();
    await memoire.declarer("p", { typeId: "t", installationId: "i", debut: "2026-03-01T08:00", chirurgienCode: "", chirurgienNom: "", typeChirurgie: "" });
    await memoire.declarer("p", { typeId: "t", installationId: "i", debut: "2026-03-02T08:00", chirurgienCode: "", chirurgienNom: "", typeChirurgie: "" });

    // Act
    await memoire.retirer("p", "x-1", "2026-03-04T08:00");

    // Assert
    expect(memoire.expositions.map((exposition) => exposition.fin)).toEqual(["2026-03-04T08:00", null]);
  });

  it("conserve les modes quand le catalogue désigné ne change pas", async () => {
    // Arrange
    const memoire = new ExpositionMemoire();
    await memoire.designer("k");
    await memoire.definirDenombrements([{ typeId: "t", mode: "JOURS" }]);

    // Act
    await memoire.designer("k");

    // Assert
    expect(memoire.parametres.denombrements).toHaveLength(1);
  });
});
