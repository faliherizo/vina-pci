import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { rendreRoute } from "../../test/rendu";

describe("routes", () => {
  it("mène à la recherche de patients par défaut", async () => {
    // Act
    rendreRoute("/");

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Recherche de patients" })).toBeInTheDocument();
  });

  it("mène à l'administration des types d'identifiant depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Types d'identifiant" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Types d'identifiant patient" })).toBeInTheDocument();
  });
});
