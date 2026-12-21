import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { rendreAvecTraductions } from "../../../test/rendu";
import { ChampTexteLong } from "./ChampTexteLong";

const REQUIS = new ErreurApi(400, "commun.validation.invalide", [{ champ: "description", code: "commun.validation.requis" }]);

describe("ChampTexteLong (WCAG 3.3.1)", () => {
  it("relie l'aide puis l'erreur du champ à la zone de texte, qu'il marque invalide", () => {
    // Act
    rendreAvecTraductions(<ChampTexteLong libelle="Description" nom="description" erreur={REQUIS} aide="Sans renseignement de santé." />);

    // Assert
    const champ = screen.getByRole("textbox", { name: "Description" });
    expect(champ).toHaveAccessibleDescription("Sans renseignement de santé. Ce champ est requis.");
    expect(champ).toHaveAttribute("aria-invalid", "true");
    expect(screen.getByText("Ce champ est requis.")).toHaveClass("erreur-champ");
  });

  it("ne relie que l'aide à un champ sans erreur", () => {
    // Act
    rendreAvecTraductions(<ChampTexteLong libelle="Description" nom="description" erreur={null} aide="Sans renseignement de santé." />);

    // Assert
    const champ = screen.getByRole("textbox", { name: "Description" });
    expect(champ).toHaveAccessibleDescription("Sans renseignement de santé.");
    expect(champ).toHaveAttribute("aria-invalid", "false");
  });

  it("ne relie que l'erreur à un champ sans aide", () => {
    // Act
    rendreAvecTraductions(<ChampTexteLong libelle="Description" nom="description" erreur={REQUIS} />);

    // Assert
    expect(screen.getByRole("textbox", { name: "Description" })).toHaveAccessibleDescription("Ce champ est requis.");
  });

  it("ne décrit pas un champ sans aide ni erreur, même si l'erreur vise un autre champ", () => {
    // Act
    rendreAvecTraductions(<ChampTexteLong libelle="Titre" nom="titre" erreur={REQUIS} estDesactive />);

    // Assert
    const champ = screen.getByRole("textbox", { name: "Titre" });
    expect(champ).not.toHaveAttribute("aria-describedby");
    expect(champ).toBeDisabled();
    expect(screen.queryByText("Ce champ est requis.")).not.toBeInTheDocument();
  });
});
