import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import { rendreRoute } from "../../../test/rendu";

describe("PageIndicateurs", () => {
  it("liste la définition lisible de chaque indicateur et sa version", async () => {
    // Act
    const { container } = rendreRoute("/administration/indicateurs", { analytique: memoire() });

    // Assert
    const ligne = await screen.findByRole("row", { name: /^sarm-1000 — SARM nosocomial/ }, { timeout: 5000 });
    expect(within(ligne).getAllByRole("cell").map((cellule) => cellule.textContent)).toEqual(["SARM — SARM", "CONFIRME — CONFIRME",
      "Patients-jours", "1000", "1", "Réviser sarm-1000"]);
    expect(await violations(container)).toEqual([]);
  });

  it("crée un indicateur sur un type d'exposition dans la modale", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/indicateurs", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Nouvel indicateur" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.type(within(modale).getByLabelText("Code"), "pav-1000");
    await utilisateur.type(within(modale).getByLabelText("Libellé (français)"), "PAV");
    await utilisateur.selectOptions(within(modale).getByLabelText("Programme de surveillance"), "p-sarm");
    await utilisateur.click(within(modale).getByLabelText("CONFIRME — CONFIRME"));
    await utilisateur.selectOptions(within(modale).getByLabelText("Dénominateur"), "EXPOSITION");
    await utilisateur.selectOptions(within(modale).getByLabelText("Type d'exposition (dénominateur « exposition »)"), "t-vent");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'indicateur" }));

    // Assert
    expect(await screen.findByRole("row", { name: /^pav-1000 — PAV/ })).toHaveTextContent("VENTILATEUR — VENTILATEUR");
    expect(analytique.indicateurs.at(-1)?.formule.etats).toEqual(["e-confirme"]);
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("signale l'erreur de saisie sur son champ, dans la modale", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/indicateurs", { analytique: memoire() });
    await utilisateur.click(await screen.findByRole("button", { name: "Nouvel indicateur" }, { timeout: 5000 }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer l'indicateur" }));

    // Assert
    expect(await screen.findByText("Le code compte de 1 à 40 caractères : lettres minuscules, chiffres ou traits d'union."))
      .toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("révise la formule en nouvelle version", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/indicateurs", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Réviser sarm-1000" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog");
    await utilisateur.clear(within(modale).getByLabelText("Multiplicateur"));
    await utilisateur.type(within(modale).getByLabelText("Multiplicateur"), "100");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer la nouvelle version" }));

    // Assert
    const ligne = await screen.findByRole("row", { name: /^sarm-1000 — SARM nosocomial .* 100 2/ });
    expect(ligne).toBeInTheDocument();
    expect(analytique.indicateurs[0]?.formule.etats).toEqual(["e-confirme"]);
  });

  it("signale l'erreur de révision et un tenant sans indicateur", async () => {
    // Arrange
    const analytique = memoire();
    analytique.reviser = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/indicateurs", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Réviser sarm-1000" }, { timeout: 5000 }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer la nouvelle version" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("annonce l'absence d'indicateur", async () => {
    // Arrange
    const vide = memoire();
    vide.indicateurs = [];

    // Act
    rendreRoute("/administration/indicateurs", { analytique: vide });

    // Assert
    expect(await screen.findByText("Aucun indicateur n'est encore défini.", {}, { timeout: 5000 })).toBeInTheDocument();
  });

  it("signale l'échec de lecture des paramètres", async () => {
    // Arrange
    const panne = memoire();
    panne.lireParametres = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/administration/indicateurs", { analytique: panne });

    // Assert
    expect(await screen.findByRole("alert", {}, { timeout: 5000 })).toBeInTheDocument();
  });
});
