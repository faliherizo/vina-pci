import { renderHook, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { act } from "react";
import { describe, expect, it } from "vitest";
import { ApparenceMemoire } from "../../../test/ApparenceMemoire";
import { rendreAvecTraductions } from "../../../test/rendu";
import { ContexteApparence, useTheme } from "../../application/cas-utilisation/useApparence";
import { BoutonTheme } from "./BoutonTheme";

function rendreBouton(apparence: ApparenceMemoire) {
  return rendreAvecTraductions(<ContexteApparence.Provider value={apparence}><BoutonTheme /></ContexteApparence.Provider>);
}

describe("BoutonTheme", () => {
  it("propose le thème sombre quand l'affichage est clair, et le dit dans son nom", () => {
    // Arrange
    const apparence = new ApparenceMemoire("clair");

    // Act
    rendreBouton(apparence);

    // Assert
    expect(screen.getByRole("button", { name: "Thème sombre : passer à l'affichage sombre" })).toHaveTextContent("Thème sombre");
  });

  it("propose le thème clair quand l'appareil est en mode sombre", () => {
    // Arrange
    const apparence = new ApparenceMemoire("appareil", true);

    // Act
    rendreBouton(apparence);

    // Assert
    expect(screen.getByRole("button", { name: /^Thème clair/u })).toBeInTheDocument();
  });

  it("bascule au thème proposé et l'enregistre (ST-78, règle 2)", async () => {
    // Arrange
    const apparence = new ApparenceMemoire("appareil", false);
    rendreBouton(apparence);

    // Act
    await userEvent.setup().click(screen.getByRole("button", { name: /^Thème sombre/u }));

    // Assert
    expect(apparence.preference()).toBe("sombre");
    expect(screen.getByRole("button", { name: /^Thème clair/u })).toBeInTheDocument();
  });

  it("suit l'appareil qui passe au sombre sans recharger la page (ST-78, règle 6)", () => {
    // Arrange
    const apparence = new ApparenceMemoire("appareil", false);
    rendreBouton(apparence);

    // Act
    act(() => { apparence.changerAppareil(true); });

    // Assert
    expect(screen.getByRole("button", { name: /^Thème clair/u })).toBeInTheDocument();
  });

  it("refuse d'être rendu hors de la composition de l'application", () => {
    // Arrange
    const useThemeSansFournisseur = () => useTheme();

    // Act & Assert
    expect(() => renderHook(useThemeSansFournisseur)).toThrow("ContexteApparence absent");
  });
});
