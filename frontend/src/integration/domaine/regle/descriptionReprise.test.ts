import { describe, expect, it } from "vitest";
import { CHAMPS_REPRISE_REQUIS, GABARIT_REPRISE, descriptionRepriseSaisie } from "./descriptionReprise";

describe("descriptionReprise", () => {
  it("rend la description saisie sans les colonnes laissées vides (ST-47, CA-3)", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("description.separateur", ";");
    donnees.set("colonne.IDENTIFIANT", " dossier ");
    donnees.set("colonne.AGENT", "germe");
    donnees.set("colonne.FIN", "");
    donnees.set("description.formatDate", "dd/MM/yyyy");

    // Act
    const description = descriptionRepriseSaisie(donnees);

    // Assert
    expect(description).toEqual({ separateur: ";", colonnes: { IDENTIFIANT: "dossier", AGENT: "germe" }, formatDate: "dd/MM/yyyy" });
  });

  it("propose les colonnes du gabarit pour chaque donnée obligatoire", () => {
    // Act
    const proposees = CHAMPS_REPRISE_REQUIS.map((champ) => GABARIT_REPRISE.colonnes[champ]);

    // Assert
    expect(proposees).toEqual(["identifiant", "agent", "debut"]);
  });

  it("rend une description vide sans aucun champ saisi", () => {
    // Act
    const description = descriptionRepriseSaisie(new FormData());

    // Assert
    expect(description).toEqual({ separateur: "", colonnes: {}, formatDate: "" });
  });
});
