import { describe, expect, it } from "vitest";
import { descriptionSaisie } from "./descriptionCsv";

describe("descriptionSaisie (ST-29)", () => {
  it("garde les colonnes et valeurs saisies, sans les champs laissés vides", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("separateur", ";");
    donnees.set("colonne.EVENEMENT", " mouvement ");
    donnees.set("colonne.NAM", "");
    donnees.set("evenement.A01", "ADMISSION");
    donnees.set("description.formatMoment", "dd/MM/yyyy HH:mm");
    donnees.set("description.formatNaissance", "dd/MM/yyyy");

    // Act
    const description = descriptionSaisie(donnees);

    // Assert
    expect(description).toEqual({ separateur: ";", colonnes: { EVENEMENT: "mouvement" }, evenements: { A01: "ADMISSION" },
      formatMoment: "dd/MM/yyyy HH:mm", formatNaissance: "dd/MM/yyyy" });
  });

  it("transmet la colonne facultative du type d'admission (ST-33)", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("colonne.TYPE_ADMISSION", "type_admission");

    // Act
    const description = descriptionSaisie(donnees);

    // Assert
    expect(description.colonnes).toEqual({ TYPE_ADMISSION: "type_admission" });
  });

  it("rend des valeurs vides pour un formulaire sans description", () => {
    // Act
    const description = descriptionSaisie(new FormData());

    // Assert
    expect(description).toEqual({ separateur: "", colonnes: {}, evenements: {}, formatMoment: "", formatNaissance: "" });
  });
});
