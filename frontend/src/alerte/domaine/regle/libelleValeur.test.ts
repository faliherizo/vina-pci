import { describe, expect, it } from "vitest";
import { libelleValeur } from "./libelleValeur";

describe("libelleValeur", () => {
  it.each([["v", "EPC — Entérobactérie productrice de carbapénémase"], ["inconnue", "inconnue"]])("libelle %s", (id, attendu) => {
    // Act
    const libelle = libelleValeur([{ id: "v", code: "EPC", libelles: { "fr-CA": "Entérobactérie productrice de carbapénémase" },
      estEnVigueur: true }], id, "fr-CA");

    // Assert
    expect(libelle).toBe(attendu);
  });
});
