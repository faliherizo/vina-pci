import { describe, expect, it } from "vitest";
import { bornesExercice, hauteurRelative, libelleInstallation, libelleValeur } from "./libelleAnalytique";

const VALEURS = [{ id: "p", code: "SARM", libelles: { "fr-CA": "SARM nosocomial", "en-CA": "Nosocomial MRSA" }, estEnVigueur: true }];

describe("libelleAnalytique", () => {
  it("nomme une valeur dans la langue demandée, ou par son identifiant si elle n'est plus listée", () => {
    // Act
    const libelles = [libelleValeur(VALEURS, "p", "en-CA"), libelleValeur(VALEURS, "absent", "fr-CA")];

    // Assert
    expect(libelles).toEqual(["SARM — Nosocomial MRSA", "absent"]);
  });

  it("nomme une installation, ou par son identifiant si elle n'est plus listée", () => {
    // Act
    const libelles = [libelleInstallation([{ id: "i", code: "HULL", nom: "Hull" }], "i"), libelleInstallation([], "i")];

    // Assert
    expect(libelles).toEqual(["HULL — Hull", "i"]);
  });

  it("rapporte chaque pas au plus grand, sans division par zéro", () => {
    // Act
    const hauteurs = [hauteurRelative(1, 3), hauteurRelative(3, 3), hauteurRelative(0, 0)];

    // Assert
    expect(hauteurs).toEqual([33, 100, 0]);
  });

  it("borne un exercice par sa première et sa dernière période, à vide sans période", () => {
    // Act
    const bornes = bornesExercice({ id: "x", nom: "2026-2027", periodes: [] });

    // Assert
    expect(bornes).toEqual({ debut: "", fin: "" });
  });
});
