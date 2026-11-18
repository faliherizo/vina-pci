import { describe, expect, it } from "vitest";
import { modulesInactifs } from "./modulesInactifs";

const module = (code: string, estSocle = false) => ({ code, estSocle, estActif: true, dependances: [] });

describe("modulesInactifs", () => {
  it("désactive les modules décochés hors socle, jamais un module du socle", () => {
    // Arrange
    const modules = [module("alerte"), module("eclosion"), module("identite", true)];

    // Act
    const inactifs = modulesInactifs(modules, ["eclosion"]);

    // Assert
    expect(inactifs).toEqual(["alerte"]);
  });
});
