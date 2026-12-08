import { fireEvent, screen } from "@testing-library/react";
import { useState, type ReactNode } from "react";
import { describe, expect, it } from "vitest";
import { rendreAvecTraductions } from "../../../test/rendu";
import { Pagination } from "./Pagination";

function Navigation({ depart, total }: { readonly depart: number; readonly total: number }) {
  const [page, setPage] = useState(depart);
  return <Pagination libelle="Cas du patient" page={page} totalPages={total} onChanger={setPage} />;
}

/** Page lue sur le serveur : le clic ne fait que demander la page, qui n'arrive qu'avec la réponse (bouton « Réponse »). */
function NavigationServeur(): ReactNode {
  const [page, setPage] = useState(1);
  const [demandee, setDemandee] = useState(1);
  return (
    <>
      <Pagination libelle="Cas du patient" page={page} totalPages={2} onChanger={setDemandee} />
      <button type="button" onClick={() => { setPage(demandee); }}>Réponse</button>
    </>
  );
}

describe("Pagination (ST-59)", () => {
  it("porte le nom de la liste qu'elle pagine", () => {
    // Arrange
    const libelle = "Cas du patient";

    // Act
    rendreAvecTraductions(<Navigation depart={1} total={3} />);

    // Assert
    expect(screen.getByRole("navigation", { name: `Pagination : ${libelle}` })).toBeInTheDocument();
  });

  it("donne le focus à « Page précédente » quand « Page suivante » atteint la dernière page d'une liste de deux pages", () => {
    // Arrange
    rendreAvecTraductions(<Navigation depart={1} total={2} />);
    const suivante = screen.getByRole("button", { name: "Page suivante" });
    suivante.focus();

    // Act
    fireEvent.click(suivante);

    // Assert
    expect(suivante).toBeDisabled();
    expect(screen.getByRole("button", { name: "Page précédente" })).toHaveFocus();
  });

  it("donne le focus à « Page suivante » quand « Page précédente » atteint la première page d'une liste de deux pages", () => {
    // Arrange
    rendreAvecTraductions(<Navigation depart={2} total={2} />);
    const precedente = screen.getByRole("button", { name: "Page précédente" });
    precedente.focus();

    // Act
    fireEvent.click(precedente);

    // Assert
    expect(precedente).toBeDisabled();
    expect(screen.getByRole("button", { name: "Page suivante" })).toHaveFocus();
  });

  it("laisse le focus sur « Page suivante » tant qu'il reste des pages", () => {
    // Arrange
    rendreAvecTraductions(<Navigation depart={1} total={3} />);
    const suivante = screen.getByRole("button", { name: "Page suivante" });
    suivante.focus();

    // Act
    fireEvent.click(suivante);

    // Assert
    expect(screen.getByText("Page 2 sur 3")).toBeInTheDocument();
    expect(suivante).toHaveFocus();
  });

  it("donne le focus au bouton opposé une fois la page du serveur reçue, pas avant", () => {
    // Arrange
    rendreAvecTraductions(<NavigationServeur />);
    const suivante = screen.getByRole("button", { name: "Page suivante" });
    suivante.focus();
    fireEvent.click(suivante);
    expect(suivante).toHaveFocus();

    // Act
    fireEvent.click(screen.getByRole("button", { name: "Réponse" }));

    // Assert
    expect(screen.getByRole("button", { name: "Page précédente" })).toHaveFocus();
  });

  it("ne déplace pas le focus que l'utilisateur a porté ailleurs pendant l'attente", () => {
    // Arrange
    rendreAvecTraductions(<NavigationServeur />);
    fireEvent.click(screen.getByRole("button", { name: "Page suivante" }));
    const reponse = screen.getByRole("button", { name: "Réponse" });
    reponse.focus();

    // Act
    fireEvent.click(reponse);

    // Assert
    expect(reponse).toHaveFocus();
  });
});
