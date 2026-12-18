import { describe, expect, it } from "vitest";
import { preferenceLue, themeAffiche, themeOppose } from "./theme";

describe("preferenceLue", () => {
  it.each(["appareil", "clair", "sombre"] as const)("retient la préférence connue « %s »", (valeur) => {
    // Arrange
    const stockee = valeur;

    // Act
    const preference = preferenceLue(stockee);

    // Assert
    expect(preference).toBe(valeur);
  });

  it.each([null, "", "bleu", "SOMBRE"])("ramène à l'appareil une valeur absente ou inconnue (%s)", (valeur) => {
    // Arrange
    const stockee = valeur;

    // Act
    const preference = preferenceLue(stockee);

    // Assert
    expect(preference).toBe("appareil");
  });
});

describe("themeAffiche", () => {
  it.each([
    ["clair", true, "clair"], ["sombre", false, "sombre"], ["appareil", true, "sombre"], ["appareil", false, "clair"],
  ] as const)("affiche, pour la préférence %s et un appareil sombre=%s, le thème %s", (preference, appareilSombre, attendu) => {
    // Arrange
    const choix = preference;

    // Act
    const theme = themeAffiche(choix, appareilSombre);

    // Assert
    expect(theme).toBe(attendu);
  });
});

describe("themeOppose", () => {
  it.each([["clair", "sombre"], ["sombre", "clair"]] as const)("propose, depuis le thème %s, le thème %s", (theme, attendu) => {
    // Arrange
    const affiche = theme;

    // Act
    const propose = themeOppose(affiche);

    // Assert
    expect(propose).toBe(attendu);
  });
});
