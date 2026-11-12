import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { AlerteMemoire } from "../../../test/AlerteMemoire";
import { rendreRoute } from "../../../test/rendu";

const CATALOGUES = [{ id: "k-a", code: "agent-bmr", libelles: { "fr-CA": "Agents" } },
  { id: "k-m", code: "motif-fin", libelles: { "fr-CA": "Motifs" } }];

describe("PageParametresAlerte", () => {
  it("désigne les catalogues des agents et des motifs de fin", async () => {
    // Arrange
    const alerte = new AlerteMemoire({ catalogueAgentsId: null, catalogueMotifsFinId: null, catalogues: CATALOGUES, agents: [],
      motifsFin: [] });
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/alertes", { alerte });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les paramètres" }));
    const modale = screen.getByRole("dialog");
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des agents (BMR)"), "k-a");
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des motifs de fin de portage"), "k-m");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les paramètres" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(alerte.parametres).toMatchObject({ catalogueAgentsId: "k-a", catalogueMotifsFinId: "k-m" });
    expect(await screen.findByText("agent-bmr — Agents")).toBeInTheDocument();
  });

  it("indique les catalogues non désignés et signale un refus", async () => {
    // Arrange
    const alerte = new AlerteMemoire();
    alerte.designer = () => Promise.reject(new Error("refus"));
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/alertes", { alerte });
    expect(await screen.findAllByText("Aucun")).toHaveLength(2);
    await utilisateur.click(screen.getByRole("button", { name: "Modifier les paramètres" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer les paramètres" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'échec du chargement", async () => {
    // Arrange
    const alerte = new AlerteMemoire();
    alerte.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/administration/alertes", { alerte });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
