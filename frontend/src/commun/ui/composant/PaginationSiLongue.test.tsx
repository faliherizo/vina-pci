import { fireEvent, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { rendreAvecTraductions } from "../../../test/rendu";
import { PaginationSiLongue } from "./PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "./useListePaginee";

function Lignes({ nombre }: { readonly nombre: number }) {
  const liste = useListePaginee(Array.from({ length: nombre }, (_, rang) => `ligne-${String(rang + 1)}`), SANS_FILTRE);
  return (
    <>
      <ul>{liste.visibles.map((ligne) => <li key={ligne}>{ligne}</li>)}</ul>
      <PaginationSiLongue liste={liste} libelle="Lignes" />
    </>
  );
}

describe("PaginationSiLongue", () => {
  it("ne propose aucune pagination à dix lignes ou moins", () => {
    // Arrange
    const nombre = 10;

    // Act
    rendreAvecTraductions(<Lignes nombre={nombre} />);

    // Assert
    expect(screen.queryByRole("navigation")).toBeNull();
    expect(screen.getAllByRole("listitem")).toHaveLength(10);
  });

  it("montre dix lignes et la pagination au-delà de dix", () => {
    // Arrange
    const nombre = 11;

    // Act
    rendreAvecTraductions(<Lignes nombre={nombre} />);

    // Assert
    expect(screen.getByRole("navigation")).toBeVisible();
    expect(screen.getAllByRole("listitem")).toHaveLength(10);
  });

  it("passe à la page suivante", () => {
    // Arrange
    rendreAvecTraductions(<Lignes nombre={11} />);

    // Act
    fireEvent.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(screen.getAllByRole("listitem").map((ligne) => ligne.textContent)).toEqual(["ligne-11"]);
  });
});
