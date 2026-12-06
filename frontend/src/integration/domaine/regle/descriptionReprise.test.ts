import { describe, expect, it } from "vitest";
import { CHAMPS_REPRISE_REQUIS, GABARITS_REPRISE, colonneDuGabarit, descriptionRepriseSaisie } from "./descriptionReprise";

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
    const description = descriptionRepriseSaisie(donnees, "PORTAGE");

    // Assert
    expect(description).toEqual({ separateur: ";", colonnes: { IDENTIFIANT: "dossier", AGENT: "germe" }, formatDate: "dd/MM/yyyy" });
  });

  it("ne retient que les données de la nature reprise (ST-48, CA-3)", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("colonne.AGENT", "germe");
    donnees.set("colonne.INSTALLATION", "site");
    donnees.set("colonne.MOTIF_LEVEE", "fin_isolement");

    // Act
    const description = descriptionRepriseSaisie(donnees, "PRECAUTION");

    // Assert
    expect(description.colonnes).toEqual({ INSTALLATION: "site", MOTIF_LEVEE: "fin_isolement" });
  });

  it("propose les colonnes du gabarit pour chaque donnée obligatoire", () => {
    // Act
    const proposees = CHAMPS_REPRISE_REQUIS.PORTAGE.map((champ) => GABARITS_REPRISE.PORTAGE.colonnes[champ]);

    // Assert
    expect(proposees).toEqual(["identifiant", "agent", "debut"]);
  });

  it("propose les colonnes et le format du gabarit des précautions (ST-48, CA-1)", () => {
    // Act
    const proposees = CHAMPS_REPRISE_REQUIS.PRECAUTION.map((champ) => GABARITS_REPRISE.PRECAUTION.colonnes[champ]);

    // Assert
    expect(proposees).toEqual(["identifiant", "installation", "type", "motif", "debut"]);
    expect(GABARITS_REPRISE.PRECAUTION.formatDate).toBe("yyyy-MM-dd HH:mm");
  });

  it("ne propose aucune colonne pour une donnée étrangère à la nature", () => {
    // Act
    const colonne = colonneDuGabarit("PRECAUTION", "AGENT");

    // Assert
    expect(colonne).toBe("");
    expect(colonneDuGabarit("PRECAUTION", "MOTIF_LEVEE")).toBe("motif_levee");
  });

  it("rend une description vide sans aucun champ saisi", () => {
    // Act
    const description = descriptionRepriseSaisie(new FormData(), "PORTAGE");

    // Assert
    expect(description).toEqual({ separateur: "", colonnes: {}, formatDate: "" });
  });
});
