import { describe, expect, it } from "vitest";
import { libelleInstallation, libelleValeur } from "./libelleMortalite";

const AGENTS = [{ id: "a-sarm", code: "SARM", libelles: { "fr-CA": "Staphylocoque doré résistant", "en-CA": "MRSA" } }];

describe("libelleMortalite", () => {
  it.each([["fr-CA", "SARM — Staphylocoque doré résistant"], ["en-CA", "SARM — MRSA"]])("libelle une valeur connue en %s", (langue, attendu) => {
    // Act
    const libelle = libelleValeur(AGENTS, "a-sarm", langue);

    // Assert
    expect(libelle).toBe(attendu);
  });

  it("rend l'identifiant d'une valeur inconnue", () => {
    // Act
    const libelle = libelleValeur(AGENTS, "a-inconnu", "fr-CA");

    // Assert
    expect(libelle).toBe("a-inconnu");
  });

  it("libelle une installation connue, l'identifiant sinon", () => {
    // Arrange
    const installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];

    // Act
    const libelles = [libelleInstallation(installations, "i-hull"), libelleInstallation(installations, "i-autre")];

    // Assert
    expect(libelles).toEqual(["HULL — Hôpital de Hull", "i-autre"]);
  });
});
