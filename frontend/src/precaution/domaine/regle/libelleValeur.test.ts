import { describe, expect, it } from "vitest";
import { libelleValeur } from "./libelleValeur";

const CONTACT = { id: "v-contact", code: "CONTACT", libelles: { "fr-CA": "Précautions contact" }, estEnVigueur: true };

describe("libelleValeur", () => {
  it("libelle une valeur listée dans la langue demandée", () => {
    // Act
    const libelle = libelleValeur([CONTACT], "v-contact", "fr-CA");

    // Assert
    expect(libelle).toBe("CONTACT — Précautions contact");
  });

  it("rend l'identifiant d'une valeur qui n'est plus listée", () => {
    // Act
    const libelle = libelleValeur([CONTACT], "v-inconnue", "fr-CA");

    // Assert
    expect(libelle).toBe("v-inconnue");
  });
});
