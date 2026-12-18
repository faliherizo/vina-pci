import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { createMemoryRouter, RouterProvider } from "react-router";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../test/accessibilite";
import { AlerteMemoire } from "../../test/AlerteMemoire";
import { ouvrirGroupe, rendreAvecTraductions, rendreRoute, sessionPlateforme } from "../../test/rendu";
import { routes } from "./routes";

describe("routes", () => {
  it("mène au tableau de bord par défaut, indicateurs de la portée compris (UI-01)", async () => {
    // Act
    const { container } = rendreRoute("/");

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Tableau de bord" })).toBeInTheDocument();
    const indicateurs = screen.getByRole("list", { name: "Indicateurs de la portée" });
    await waitFor(() => expect(within(indicateurs).getAllByRole("listitem")).toHaveLength(7));
    expect(screen.getByRole("navigation", { name: "Fil d'Ariane" })).toHaveTextContent("Vue d'ensemble");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un indicateur non disponible", async () => {
    // Arrange
    const alerte = new AlerteMemoire();
    alerte.listerAlertes = () => Promise.reject(new Error("refus"));

    // Act
    rendreRoute("/", { alerte });

    // Assert
    expect(await screen.findByText("Non disponible")).toBeInTheDocument();
  });

  it("situe la vue dans le fil d'Ariane et mène à l'accueil", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    const fil = screen.getByRole("navigation", { name: "Fil d'Ariane" });

    // Act
    await utilisateur.click(within(fil).getByRole("link", { name: "Accueil" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Tableau de bord" })).toBeInTheDocument();
    expect(within(screen.getByRole("navigation", { name: "Fil d'Ariane" })).getByText("Tableau de bord"))
      .toHaveAttribute("aria-current", "page");
  });

  it("mène à l'administration des types d'identifiant depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Configuration PCI");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Types d'identifiant" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Types d'identifiant patient" })).toBeInTheDocument();
  });

  it("mène à l'administration des installations depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Administration");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Installations et unités" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Installations et unités" })).toBeInTheDocument();
  });

  it("mène à l'administration des catalogues depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Configuration PCI");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Catalogues et correspondances" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Catalogues et correspondances" })).toBeInTheDocument();
  });

  it("mène à l'administration des accès depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Administration");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Utilisateurs et rôles" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Accès et rôles" })).toBeInTheDocument();
  });

  it("mène à l'intégration des systèmes sources depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Interopérabilité");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Flux et exceptions" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Intégration des systèmes sources" })).toBeInTheDocument();
  });

  it("mène aux paramètres des précautions depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Configuration PCI");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Précautions" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Paramètres des précautions" })).toBeInTheDocument();
  });

  it("mène aux définitions de surveillance depuis la navigation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    await ouvrirGroupe(utilisateur, "Surveillance");

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Définitions de surveillance" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Définitions de surveillance" })).toBeInTheDocument();
  });

  it("présente un chemin inconnu dans le gabarit, sans fil d'Ariane", async () => {
    // Act
    rendreRoute("/inconnue");

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Page introuvable" })).toBeInTheDocument();
    expect(screen.queryByRole("navigation", { name: "Fil d'Ariane" })).not.toBeInTheDocument();
    expect(await screen.findByRole("link", { name: "Retour au tableau de bord" })).toHaveAttribute("href", "/");
  });
});

/** Composant dont le rendu échoue, pour éprouver la frontière d'erreur de la route racine. */
function RenduEnEchec(): never {
  throw new Error("rendu impossible");
}

describe("frontière d'erreur de la route racine", () => {
  it("remplace un rendu en échec par la page d'erreur inattendue (MT-02 bis, CA-5)", async () => {
    // Arrange
    vi.spyOn(console, "error").mockImplementation(() => undefined);
    const routeur = createMemoryRouter([{ path: "/", element: <RenduEnEchec />, errorElement: routes[0]?.errorElement }]);

    // Act
    rendreAvecTraductions(<RouterProvider router={routeur} />);

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Une erreur inattendue s'est produite" })).toBeInTheDocument();
    expect(screen.queryByText("rendu impossible")).not.toBeInTheDocument();
  });
});

describe("console de la plateforme (MT-01 bis)", () => {
  it("mène un opérateur de la plateforme à la vue d'ensemble de la console, seules entrées de son menu (CA-1, MT-10 b, ST-65)", async () => {
    // Act
    rendreRoute("/", { session: sessionPlateforme() });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Vue d'ensemble de la plateforme" }, { timeout: 5000 })).toBeInTheDocument();
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
    expect(within(navigation).getAllByRole("link", { hidden: true }).map((lien) => lien.textContent)).toEqual(["Vue d'ensemble", "Tenants de la plateforme",
      "Modules", "Offres de la plateforme", "Facturation des tenants", "Arrêts planifiés", "Billets de soutien"]);
  });

  it("n'offre pas la console à un utilisateur de tenant (CA-5)", async () => {
    // Act
    rendreRoute("/");

    // Assert
    const navigation = await screen.findByRole("navigation", { name: "Navigation principale" }, { timeout: 5000 });
    await waitFor(() => { expect(within(navigation).getAllByRole("link", { hidden: true }).length).toBeGreaterThan(5); });
    expect(within(navigation).queryByRole("link", { name: "Tenants de la plateforme", hidden: true })).not.toBeInTheDocument();
  });
});

