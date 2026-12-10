import { describe, expect, it } from "vitest";
import { fonctionnaliteDe, nombreDeFonctionnalites, regrouperParFonctionnalite } from "./regroupementPermissions";

describe("fonctionnaliteDe", () => {
  it.each([
    ["surveillance.lire", "surveillance"],
    ["patient.identifiant.demasquer", "patient"],
    ["sans-point", "sans-point"],
  ] as const)("%s → %s", (code, attendue) => {
    // Act
    const fonctionnalite = fonctionnaliteDe(code);

    // Assert
    expect(fonctionnalite).toBe(attendue);
  });
});

describe("regrouperParFonctionnalite", () => {
  it("regroupe par fonctionnalité, fonctionnalités et permissions dans l'ordre des codes", () => {
    // Act
    const groupes = regrouperParFonctionnalite(["surveillance.valider", "patient.lire", "surveillance.lire",
      "patient.identifiant.demasquer"]);

    // Assert
    expect(groupes).toEqual([
      { fonctionnalite: "patient", permissions: ["patient.identifiant.demasquer", "patient.lire"] },
      { fonctionnalite: "surveillance", permissions: ["surveillance.lire", "surveillance.valider"] },
    ]);
  });

  it("ne rend aucun groupe sans permission", () => {
    // Act
    const groupes = regrouperParFonctionnalite([]);

    // Assert
    expect(groupes).toEqual([]);
  });
});

describe("nombreDeFonctionnalites", () => {
  it("compte les fonctionnalités distinctes", () => {
    // Act
    const nombre = nombreDeFonctionnalites(["patient.lire", "patient.creer", "alerte.lire"]);

    // Assert
    expect(nombre).toBe(2);
  });
});
