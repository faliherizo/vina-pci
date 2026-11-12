import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/ExpositionDonnees";
import { rendreRoute } from "../../../test/rendu";

describe("PageDenominateurs", () => {
  it("calcule les patients-jours et les dénominateurs par type", async () => {
    // Arrange
    const exposition = memoire();
    exposition.denominateurs = { patientsJours: 22, valeurs: [{ typeId: "x-vent", mode: "JOURS", valeur: 3 },
      { typeId: "x-int", mode: "EVENEMENTS", valeur: 1 }] };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/surveillance/denominateurs", { exposition });
    await screen.findByRole("option", { name: "HULL — Hôpital de Hull" }, { timeout: 5000 });
    await utilisateur.selectOptions(screen.getByLabelText("Installation"), "i-hull");
    await utilisateur.type(screen.getByLabelText("Premier jour"), "2026-03-01");
    await utilisateur.type(screen.getByLabelText("Dernier jour"), "2026-03-31");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Calculer" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Dénominateurs de la période" });
    expect(within(tableau).getByRole("row", { name: "Patients-jours Jours-exposition 22" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "VENTILATEUR — VENTILATEUR Jours-exposition 3" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "INTERVENTION — INTERVENTION Nombre d'expositions 1" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("signale une période incomplète sur son champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/surveillance/denominateurs", { exposition: memoire() });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Calculer" }));

    // Assert
    expect(await screen.findByText("Indiquez le début de la période.")).toBeInTheDocument();
  });

  it("signale l'échec de lecture des paramètres", async () => {
    // Arrange
    const exposition = memoire();
    exposition.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/surveillance/denominateurs", { exposition });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
