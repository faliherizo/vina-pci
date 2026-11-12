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

  it("mène à l'administration des installations depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Installations" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Installations et unités" })).toBeInTheDocument();
  });

  it("mène à l'administration des catalogues depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Catalogues" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Catalogues et correspondances" })).toBeInTheDocument();
  });

  it("mène à l'administration des accès depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Accès" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Accès et rôles" })).toBeInTheDocument();
  });

  it("mène à l'intégration des systèmes sources depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Intégration" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Intégration des systèmes sources" })).toBeInTheDocument();
  });

  it("mène aux paramètres des précautions depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Précautions" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Paramètres des précautions" })).toBeInTheDocument();
  });

  it("mène aux définitions de surveillance depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");

    // Act
    await utilisateur.click(screen.getByRole("link", { name: "Surveillance" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Définitions de surveillance" })).toBeInTheDocument();
  });
});
