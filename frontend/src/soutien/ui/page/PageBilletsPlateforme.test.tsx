import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";
import { billetExemple, SoutienMemoire } from "../../../test/SoutienMemoire";

function memoire(): SoutienMemoire {
  const billets = new SoutienMemoire();
  billets.billets = [billetExemple({ id: "b-1", titre: "Recherche bloquée", priorite: "P1", estEnRetard: true, echeance: "2026-12-09T19:00:00.000Z" }),
    billetExemple({ id: "b-2", titre: "Question d'export", priorite: "P4", echeance: "2026-12-16T15:00:00.000Z", locataireCode: "cisss-b" }),
    billetExemple({ id: "b-3", titre: "Ancien billet", statut: "FERME" })];
  return billets;
}

describe("PageBilletsPlateforme (ST-68, CA-4, UI-97)", () => {
  it("montre la synthèse et la file des billets ouverts, triée par échéance, avec le code du tenant", async () => {
    // Act
    const { container } = rendreRoute("/plateforme/billets", { session: sessionPlateforme(), billetsPlateforme: memoire() });

    // Assert
    const tableau = await screen.findByRole("table", { name: "File des billets" }, { timeout: 5000 });
    expect(within(tableau).getAllByRole("link").map((lien) => lien.textContent)).toEqual(["Recherche bloquée", "Question d'export"]);
    expect(within(tableau).getByText("cisss-b")).toBeInTheDocument();
    expect(within(tableau).getByText("En retard")).toBeInTheDocument();
    const synthese = screen.getByRole("status");
    expect(await within(synthese).findAllByRole("listitem")).toHaveLength(5);
    expect(synthese).toHaveTextContent("P1 — Haute1P2 — Moyenne0P3 — Basse0P4 — Information1En retard1");
    expect(await violations(container)).toEqual([]);
  });

  it("filtre par priorité et statut, puis inclut les billets fermés", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets", { session: sessionPlateforme(), billetsPlateforme: billets });
    await screen.findByRole("table", { name: "File des billets" }, { timeout: 5000 });
    await utilisateur.selectOptions(screen.getByLabelText("Priorité"), "P1");
    await utilisateur.selectOptions(screen.getByLabelText("Statut"), "NOUVEAU");

    // Act
    await utilisateur.click(screen.getByLabelText("Billets ouverts seulement"));

    // Assert
    expect(billets.derniersFiltres).toEqual({ priorite: "P1", statut: "NOUVEAU", ouverts: false });
    expect(await screen.findByRole("link", { name: "Recherche bloquée" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Question d'export" })).not.toBeInTheDocument();
  });

  it("revient à tous les statuts et toutes les priorités", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets", { session: sessionPlateforme(), billetsPlateforme: billets });
    await screen.findByRole("table", { name: "File des billets" }, { timeout: 5000 });
    await utilisateur.selectOptions(screen.getByLabelText("Statut"), "FERME");
    await utilisateur.selectOptions(screen.getByLabelText("Priorité"), "P2");
    expect(await screen.findByText("Aucun billet ne correspond aux filtres.")).toBeInTheDocument();
    await utilisateur.selectOptions(screen.getByLabelText("Priorité"), "");

    // Act
    await utilisateur.selectOptions(screen.getByLabelText("Statut"), "");

    // Assert
    expect(billets.derniersFiltres).toEqual({ priorite: null, statut: null, ouverts: true });
  });

  it("pagine la file lue sur le serveur", async () => {
    // Arrange
    const billets = new SoutienMemoire();
    billets.billets = Array.from({ length: 21 }, (_, rang) => billetExemple({ id: `b-${String(rang)}`, titre: `Billet ${String(rang)}`,
      echeance: `2026-12-${String(10 + Math.floor(rang / 10))}T${String(10 + (rang % 10))}:00:00.000Z` }));
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets", { session: sessionPlateforme(), billetsPlateforme: billets });
    await screen.findByRole("link", { name: "Billet 0" }, { timeout: 5000 });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(await screen.findByRole("link", { name: "Billet 20" })).toBeInTheDocument();
  });

  it("annonce un refus de lecture de la file et de la synthèse", async () => {
    // Arrange
    const billets = memoire();
    const refus = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse", []));
    billets.file = refus;
    billets.synthese = refus;

    // Act
    rendreRoute("/plateforme/billets", { session: sessionPlateforme(), billetsPlateforme: billets });

    // Assert
    await waitFor(() => { expect(screen.getAllByText("Vous n'avez pas la permission pour cette action.")).toHaveLength(2); });
  });
});
