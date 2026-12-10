import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";
import { billetExemple, SoutienMemoire } from "../../../test/SoutienMemoire";

describe("PageMesBillets (ST-68, CA-3, UI-96)", () => {
  it("liste les billets du demandeur, sans colonne tenant, retard écrit en toutes lettres", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ estEnRetard: true, priorite: "P1" })];

    // Act
    const { container } = rendreRoute("/soutien/billets", { soutien });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Mes billets de soutien" }, { timeout: 5000 });
    expect(within(tableau).queryByRole("columnheader", { name: "Tenant" })).not.toBeInTheDocument();
    expect(within(tableau).getByRole("link", { name: "La recherche ne répond plus" })).toHaveAttribute("href", "/soutien/billets/b-1");
    expect(within(tableau).getByText("P1 — Haute")).toBeInTheDocument();
    expect(within(tableau).getByText("En retard")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("pagine la liste lue sur le serveur", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = Array.from({ length: 21 }, (_, rang) => billetExemple({ id: `b-${String(rang)}`, titre: `Billet ${String(rang)}` }));
    const utilisateur = userEvent.setup();
    rendreRoute("/soutien/billets", { soutien });
    await screen.findByRole("link", { name: "Billet 0" }, { timeout: 5000 });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(await screen.findByRole("link", { name: "Billet 20" })).toBeInTheDocument();
    expect(screen.getByText("Page 2 sur 2")).toBeInTheDocument();
  });

  it("annonce l'absence de billet", async () => {
    // Act
    rendreRoute("/soutien/billets", { soutien: new SoutienMemoire() });

    // Assert
    expect(await screen.findByText("Vous n'avez signalé aucun problème.", undefined, { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce un refus du serveur", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.mesBillets = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse", []));

    // Act
    rendreRoute("/soutien/billets", { soutien });

    // Assert
    expect(await screen.findByText("Vous n'avez pas la permission pour cette action.", undefined, { timeout: 5000 })).toBeInTheDocument();
  });
});
