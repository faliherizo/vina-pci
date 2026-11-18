import { describe, expect, it } from "vitest";
import type { Offre } from "../modele/Locataire";
import { entierSaisi, licencesEnSus, modulesPlaces, placeDansOffre } from "./offres";

const ESSENTIELLE: Offre = { id: "o-1", code: "essentielle", nom: "Essentielle", modulesInclus: ["surveillance"], modulesOptionnels: ["alerte"],
  licencesIncluses: 10, plafondLicences: 15 };

describe("règles des offres", () => {
  it.each([["", null], [" 12 ", 12], ["0", 0], ["1.5", -1], ["douze", -1]])("lit la saisie « %s »", (texte, attendu) => {
    // Act
    const nombre = entierSaisi(texte);

    // Assert
    expect(nombre).toBe(attendu);
  });

  it.each([[null, 4, 0], [ESSENTIELLE, 8, 0], [ESSENTIELLE, 13, 3]])("compte les licences en sus (%#)", (offre, actives, enSus) => {
    // Act
    const resultat = licencesEnSus({ offre, licencesActives: actives });

    // Assert
    expect(resultat).toBe(enSus);
  });

  it.each([[ESSENTIELLE, "surveillance", "inclus"], [ESSENTIELLE, "alerte", "optionnel"], [ESSENTIELLE, "eclosion", "aucune"],
    [null, "alerte", "aucune"]] as const)("situe un module dans l'offre (%#)", (offre, module, place) => {
    // Act
    const resultat = placeDansOffre(offre, module);

    // Assert
    expect(resultat).toBe(place);
  });

  it("regroupe les modules choisis par place", () => {
    // Arrange
    const choix = new Map([["surveillance", "inclus"], ["alerte", "optionnel"], ["eclosion", "aucune"], ["analytique", "inclus"]]);

    // Act
    const inclus = modulesPlaces(choix, "inclus");

    // Assert
    expect(inclus).toEqual(["surveillance", "analytique"]);
  });
});
