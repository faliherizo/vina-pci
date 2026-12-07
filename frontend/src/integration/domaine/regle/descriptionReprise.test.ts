import { describe, expect, it } from "vitest";
import {
  CHAMPS_REPRISE, CHAMPS_REPRISE_REQUIS, GABARITS_REPRISE, NATURES_REPRISE, colonneDuGabarit, descriptionRepriseSaisie,
  exigeTypeIdentifiant,
} from "./descriptionReprise";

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

  it("offre l'identité facultative de l'usager aux seuls portages et précautions, hors gabarit (ST-53, CA-1, CA-8)", () => {
    // Act
    const identites = NATURES_REPRISE.map((nature) => CHAMPS_REPRISE[nature].filter((champ) => ["NOM", "PRENOM", "NAISSANCE"].includes(champ)));

    // Assert
    expect(identites).toEqual([["NOM", "PRENOM", "NAISSANCE"], ["NOM", "PRENOM", "NAISSANCE"], [], []]);
    expect(GABARITS_REPRISE.PORTAGE.colonnes.NOM).toBeUndefined();
    expect(CHAMPS_REPRISE_REQUIS.PRECAUTION).not.toContain("NAISSANCE");
  });

  it("offre les notes et le prélèvement d'origine aux seuls portages et précautions, hors gabarit (ST-54, CA-1, CA-7)", () => {
    // Act
    const origines = NATURES_REPRISE.map((nature) => CHAMPS_REPRISE[nature].filter((champ) => ["NOTES", "PRELEVEMENT", "RESULTAT"].includes(champ)));

    // Assert
    expect(origines).toEqual([["NOTES", "PRELEVEMENT", "RESULTAT"], ["NOTES", "PRELEVEMENT", "RESULTAT"], [], []]);
    expect(GABARITS_REPRISE.PRECAUTION.colonnes.NOTES).toBeUndefined();
  });

  it("propose les colonnes et le format du gabarit des cas, toutes obligatoires (ST-49, CA-1)", () => {
    // Act
    const proposees = CHAMPS_REPRISE_REQUIS.CAS.map((champ) => GABARITS_REPRISE.CAS.colonnes[champ]);

    // Assert
    expect(proposees).toEqual(["identifiant", "installation", "programme", "etat", "debut"]);
    expect(GABARITS_REPRISE.CAS.formatDate).toBe("yyyy-MM-dd");
  });

  it("ne retient que les données des cas pour un fichier de cas décrit (ST-49, CA-3)", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("colonne.TYPE", "isolement");
    donnees.set("colonne.PROGRAMME", "prog");
    donnees.set("colonne.ETAT", "statut");

    // Act
    const description = descriptionRepriseSaisie(donnees, "CAS");

    // Assert
    expect(description.colonnes).toEqual({ PROGRAMME: "prog", ETAT: "statut" });
  });

  it("propose les colonnes obligatoires et le format du gabarit des éclosions (ST-50, CA-1)", () => {
    // Act
    const proposees = CHAMPS_REPRISE_REQUIS.ECLOSION.map((champ) => GABARITS_REPRISE.ECLOSION.colonnes[champ]);

    // Assert
    expect(proposees).toEqual(["numero", "installations", "categorie", "debut"]);
    expect(GABARITS_REPRISE.ECLOSION.formatDate).toBe("yyyy-MM-dd");
  });

  it("ne retient que les données des éclosions pour un fichier d'éclosions décrit (ST-50, CA-3)", () => {
    // Arrange
    const donnees = new FormData();
    donnees.set("colonne.IDENTIFIANT", "dossier");
    donnees.set("colonne.NUMERO", "no");
    donnees.set("colonne.CLOTURE", "fin");

    // Act
    const description = descriptionRepriseSaisie(donnees, "ECLOSION");

    // Assert
    expect(description.colonnes).toEqual({ NUMERO: "no", CLOTURE: "fin" });
  });

  it("n'exige un type d'identifiant que pour une nature qui désigne un patient (ST-50, R-3)", () => {
    // Act
    const exigences = (["PORTAGE", "PRECAUTION", "CAS", "ECLOSION"] as const).map(exigeTypeIdentifiant);

    // Assert
    expect(exigences).toEqual([true, true, true, false]);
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
