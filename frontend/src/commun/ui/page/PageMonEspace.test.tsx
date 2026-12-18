import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ApparenceMemoire } from "../../../test/ApparenceMemoire";
import { rendreRoute } from "../../../test/rendu";

describe("PageMonEspace", () => {
  it("présente les trois préférences, celle de l'appareil cochée par défaut (ST-78, CA-3)", async () => {
    // Arrange
    const apparence = new ApparenceMemoire();

    // Act
    rendreRoute("/mon-espace", { apparence });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Mon espace" })).toBeInTheDocument();
    expect(screen.getByRole("radio", { name: "Celui de l'appareil" })).toBeChecked();
    expect(screen.getByRole("radio", { name: "Clair" })).not.toBeChecked();
    expect(screen.getByRole("radio", { name: "Sombre" })).toHaveAccessibleDescription(/Fond sombre en tout temps/u);
    expect(screen.getByRole("status")).toHaveTextContent("");
  });

  it("applique et annonce le thème choisi, sans bouton d'enregistrement", async () => {
    // Arrange
    const apparence = new ApparenceMemoire();
    rendreRoute("/mon-espace", { apparence });

    // Act
    await userEvent.setup().click(await screen.findByRole("radio", { name: "Sombre" }));

    // Assert
    expect(apparence.preference()).toBe("sombre");
    expect(screen.getByRole("radio", { name: "Sombre" })).toBeChecked();
    expect(screen.getByRole("status")).toHaveTextContent("Thème enregistré.");
  });

  it("est atteinte depuis la navigation et offre la bascule du bandeau sur chaque écran", async () => {
    // Arrange
    const apparence = new ApparenceMemoire("clair");

    // Act
    rendreRoute("/", { apparence });

    // Assert
    expect(await screen.findByRole("link", { name: "Mon espace", hidden: true })).toHaveAttribute("href", "/mon-espace");
    expect(screen.getByRole("button", { name: /^Thème sombre/u })).toBeInTheDocument();
  });
});
