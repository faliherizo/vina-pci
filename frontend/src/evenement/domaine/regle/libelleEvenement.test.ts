import { describe, expect, it } from "vitest";
import type { ChampSaisie, Evenement } from "../modele/Evenement";
import { libelleOption, valeurAffichee } from "./libelleEvenement";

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
});
