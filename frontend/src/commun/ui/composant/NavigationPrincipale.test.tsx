import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";

/** Petit écran simulé : `matchMedia` ne correspond jamais à la largeur de bureau. */
function petitEcran(): void {
  vi.stubGlobal("matchMedia", (requete: string) => ({ matches: false, media: requete }));
}

describe("NavigationPrincipale", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("ferme puis rouvre la navigation par le bouton Menu", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/patients");
    const bouton = screen.getByRole("button", { name: "Menu" });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(bouton).toHaveAttribute("aria-expanded", "false");
    expect(screen.queryByRole("navigation", { name: "Navigation principale" })).not.toBeInTheDocument();
    await utilisateur.click(bouton);
    expect(screen.getByRole("navigation", { name: "Navigation principale" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("ferme tous les sous-menus à l'ouverture, même celui de la page affichée", async () => {
    // Arrange
    rendreRoute("/patients");

    // Act
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });

    // Assert
    expect(await within(navigation).findByRole("button", { name: "Patients" })).toHaveAttribute("aria-expanded", "false");
    expect(within(navigation).queryAllByRole("button", { expanded: true })).toEqual([]);
    expect(within(navigation).queryAllByRole("link")).toEqual([]);
  });

  it("déplie un sous-menu sans toucher aux autres", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
    const configuration = await within(navigation).findByRole("button", { name: "Configuration PCI" });

    // Act
    await utilisateur.click(configuration);

    // Assert
    expect(configuration).toHaveAttribute("aria-expanded", "true");
    expect(within(navigation).getByRole("link", { name: "Catalogues et correspondances" })).toBeInTheDocument();
    expect(within(navigation).queryByRole("link", { name: "Recherche patient" })).not.toBeInTheDocument();
  });

  it("replie un sous-menu déplié", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    const navigation = screen.getByRole("navigation", { name: "Navigation principale" });
    const patients = await within(navigation).findByRole("button", { name: "Patients" });
    await utilisateur.click(patients);

    // Act
    await utilisateur.click(patients);

    // Assert
    expect(patients).toHaveAttribute("aria-expanded", "false");
    expect(within(navigation).queryByRole("link", { name: "Recherche patient" })).not.toBeInTheDocument();
  });

  it("est replié d'office sur un petit écran et se referme après une navigation", async () => {
    // Arrange
    petitEcran();
    const utilisateur = userEvent.setup();
    rendreRoute("/patients");
    const bouton = screen.getByRole("button", { name: "Menu" });
    expect(bouton).toHaveAttribute("aria-expanded", "false");
    await utilisateur.click(bouton);
    await utilisateur.click(await screen.findByRole("button", { name: "Éclosions" }));

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Registre des éclosions" }));

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Éclosions" })).toBeInTheDocument();
    expect(bouton).toHaveAttribute("aria-expanded", "false");
  });
});
