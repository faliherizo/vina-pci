import { fireEvent, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { rendreAvecTraductions } from "../../../test/rendu";
import type { Taxe } from "../../domaine/modele/Locataire";
import { TableauTaxes } from "./TableauTaxes";

function taxe(rang: number): Taxe {
  return { id: `taxe-${String(rang)}`, code: `T${String(rang)}`, libelle: `Taxe ${String(rang)}`, taux: 5, ordre: rang, estActive: true };
}

const QUINZE = Array.from({ length: 15 }, (_, rang) => taxe(rang + 1));

describe("TableauTaxes (ST-58)", () => {
  it("n'affiche que les dix premières taxes d'une liste plus longue", () => {
    // Arrange
    const onModifier = vi.fn();

    // Act
    rendreAvecTraductions(<TableauTaxes taxes={QUINZE} onModifier={onModifier} />);

    // Assert
    expect(screen.getAllByRole("row")).toHaveLength(1 + 10);
    expect(screen.getByRole("navigation")).toBeInTheDocument();
  });

  it("affiche les taxes suivantes à la page 2", () => {
    // Arrange
    rendreAvecTraductions(<TableauTaxes taxes={QUINZE} onModifier={vi.fn()} />);

    // Act
    fireEvent.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(screen.getByText("T15")).toBeInTheDocument();
    expect(screen.queryByText("T1")).toBeNull();
  });
});
