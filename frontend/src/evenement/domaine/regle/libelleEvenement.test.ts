import { describe, expect, it } from "vitest";
import type { ChampSaisie, Evenement } from "../modele/Evenement";
import { champsDeListe, libelleOption, libelleValeurRapport, valeurAffichee } from "./libelleEvenement";

const SITE: ChampSaisie = { code: "site", libelles: { "fr-CA": "Site" }, type: "LISTE", estObligatoire: true, longueurMaximale: null, minimum: null,
  maximum: null, options: [] };
const NOTE: ChampSaisie = { ...SITE, code: "note", type: "TEXTE" };
const EVENEMENT: Evenement = { id: "e", formulaire: null, version: 1, installationId: "i", moment: "2026-11-10T08:00", declarePar: "moi",
  valeurs: { site: "v-profond", note: "Écoulement" }, valeursDeListe: { "v-profond": { id: "v-profond", code: "PROFOND", libelles: { "fr-CA": "Profond" } } } };

describe("libelleEvenement", () => {
  it("libelle les valeurs de liste et rend les autres telles quelles", () => {
    // Act
    const valeurs = [valeurAffichee(EVENEMENT, SITE, "fr-CA"), valeurAffichee(EVENEMENT, NOTE, "fr-CA"),
      valeurAffichee(EVENEMENT, { ...NOTE, code: "absent" }, "fr-CA")];

    // Assert
    expect(valeurs).toEqual(["PROFOND — Profond", "Écoulement", null]);
  });

  it("rend l'identifiant d'une valeur de liste devenue inconnue", () => {
    // Act
    const libelle = libelleOption(undefined, "v-x", "fr-CA");

    // Assert
    expect(libelle).toBe("v-x");
  });

  it("ne retient que les champs de liste d'un formulaire, aucun sans formulaire (ST-19)", () => {
    // Act
    const champs = [champsDeListe({ id: "f", code: "f", libelles: {}, version: 1, champs: [SITE, NOTE] }), champsDeListe(undefined)];

    // Assert
    expect(champs).toEqual([[SITE], []]);
  });

  it("libelle une valeur de répartition, ou la garde telle quelle si elle est inconnue (ST-19)", () => {
    // Arrange
    const champ = { ...SITE, options: [{ id: "v-deces", code: "DECES", libelles: { "fr-CA": "Décès" } }] };

    // Act
    const libelles = [libelleValeurRapport(champ, "v-deces", "fr-CA"), libelleValeurRapport(undefined, "v-x", "fr-CA")];

    // Assert
    expect(libelles).toEqual(["DECES — Décès", "v-x"]);
  });
});
