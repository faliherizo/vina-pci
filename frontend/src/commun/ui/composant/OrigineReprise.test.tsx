import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { rendreAvecTraductions } from "../../../test/rendu";
import { OrigineReprise } from "./OrigineReprise";

describe("OrigineReprise", () => {
  it("déplie les notes et le prélèvement d'origine d'une donnée reprise (ST-54, CA-3)", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreAvecTraductions(
      <OrigineReprise origine={{ notes: "Porteur connu.\nSuivi annuel", prelevementLe: "2025-03-10", resultat: "POSITIF" }} />);

    // Act
    await utilisateur.click(screen.getByText("Origine (système maison)"));

    // Assert
    expect(screen.getByText("Origine (système maison)").closest("details")).toHaveAttribute("open");
    expect(screen.getByText("Notes complémentaires")).toBeVisible();
    expect(screen.getByText(/Porteur connu\.\s+Suivi annuel/)).toBeVisible();
    expect(screen.getByText("2025-03-10 — POSITIF")).toBeVisible();
    expect(await violations(container)).toEqual([]);
  });

  it("atteint le résumé repliable au clavier", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreAvecTraductions(<OrigineReprise origine={{ notes: "Notes", prelevementLe: null, resultat: null }} />);

    // Act
    await utilisateur.tab();

    // Assert
    expect(screen.getByText("Origine (système maison)")).toHaveFocus();
  });

  it("ne montre que les notes d'une origine sans prélèvement", () => {
    // Act
    rendreAvecTraductions(<OrigineReprise origine={{ notes: "Notes seules", prelevementLe: null, resultat: null }} />);

    // Assert
    expect(screen.queryByText("Prélèvement d'origine")).not.toBeInTheDocument();
    expect(screen.getByText("Notes seules")).toBeInTheDocument();
  });

  it("ne montre que le prélèvement d'une origine sans notes", () => {
    // Act
    rendreAvecTraductions(<OrigineReprise origine={{ notes: null, prelevementLe: "2025-03-10", resultat: null }} />);

    // Assert
    expect(screen.queryByText("Notes complémentaires")).not.toBeInTheDocument();
    expect(screen.getByText("2025-03-10 —")).toBeInTheDocument();
  });

  it("ne rend rien pour une donnée saisie dans la plateforme", () => {
    // Act
    const { container } = rendreAvecTraductions(<OrigineReprise origine={null} />);

    // Assert
    expect(container).toBeEmptyDOMElement();
  });
});
