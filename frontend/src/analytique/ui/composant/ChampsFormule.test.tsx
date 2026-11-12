import { screen, within } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { PARAMETRES } from "../../../test/AnalytiqueDonnees";
import { rendreAvecTraductions } from "../../../test/rendu";
import type { Indicateur } from "../../domaine/modele/Analytique";
import { ChampsFormule } from "./ChampsFormule";
import { LigneIndicateur } from "./LigneIndicateur";

const PAV: Indicateur = { id: "ind-pav", code: "pav-1000", libelles: { "fr-CA": "PAV" }, version: 3,
  formule: { programmeId: "p-sarm", etats: [], denominateur: "EXPOSITION", typeExpositionId: "t-vent", multiplicateur: 1000 } };

describe("ChampsFormule", () => {
  it("propose la formule enregistrée d'un indicateur sur exposition", () => {
    // Act
    rendreAvecTraductions(<form><ChampsFormule parametres={PARAMETRES} erreur={null} formule={PAV.formule} /></form>);

    // Assert
    expect(screen.getByLabelText("Type d'exposition (dénominateur « exposition »)")).toHaveValue("t-vent");
    expect(screen.getByLabelText("Dénominateur")).toHaveValue("EXPOSITION");
    expect(screen.getByLabelText("CONFIRME — CONFIRME")).not.toBeChecked();
    expect(screen.queryByRole("option", { name: "ANCIEN — ANCIEN" })).not.toBeInTheDocument();
  });

  it("relie l'erreur des états à leur groupe", () => {
    // Act
    rendreAvecTraductions(<form><ChampsFormule parametres={PARAMETRES}
      erreur={new ErreurApi(400, "commun.validation.invalide", [{ champ: "etats", code: "analytique.formule.etat-inconnu" }])} /></form>);

    // Assert
    expect(screen.getByRole("group", { name: "États retenus" })).toHaveAccessibleDescription(
      "Choisissez des états en vigueur du workflow des cas.");
  });
});

describe("LigneIndicateur", () => {
  it("décrit un indicateur sur exposition retenant tous les états", () => {
    // Act
    rendreAvecTraductions(<table><tbody><LigneIndicateur indicateur={PAV} parametres={PARAMETRES} onReviser={() => undefined} /></tbody></table>);

    // Assert
    expect(within(screen.getByRole("row")).getAllByRole("cell").map((cellule) => cellule.textContent))
      .toEqual(["SARM — SARM", "Tous les états", "VENTILATEUR — VENTILATEUR", "1000", "3", "Réviser pav-1000"]);
  });
});
