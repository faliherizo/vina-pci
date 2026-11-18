import { describe, expect, it } from "vitest";
import { valeursProposees } from "./valeursProposees";

const valeur = (id: string, estEnVigueur: boolean) => ({ id, code: id, libelles: {}, estEnVigueur });

describe("valeursProposees", () => {
  it("garde les valeurs en vigueur et celles déjà désignées", () => {
    // Arrange
    const valeurs = [valeur("a", true), valeur("b", false), valeur("c", false)];

    // Act
    const proposees = valeursProposees(valeurs, ["b"]);

    // Assert
    expect(proposees.map((proposee) => proposee.id)).toEqual(["a", "b"]);
  });
});
