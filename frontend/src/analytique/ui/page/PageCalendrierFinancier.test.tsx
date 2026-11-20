import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import { rendreRoute } from "../../../test/rendu";

const PROPOSITION = [{ numero: 1, debut: "2026-04-01", fin: "2026-09-30" }, { numero: 2, debut: "2026-10-01", fin: "2027-03-31" }];

describe("PageCalendrierFinancier", () => {
  it("annonce un calendrier vide et reste accessible", async () => {
    // Arrange
    const analytique = memoire();

    // Act
    const { container } = rendreRoute("/administration/calendrier-financier", { analytique });

    // Assert
    expect(await screen.findByText("Aucun exercice n'est encore défini.", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("propose des périodes, les enregistre et liste l'exercice", async () => {
    // Arrange
    const analytique = memoire();
    analytique.proposition = PROPOSITION;
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Définir un exercice" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Définir un exercice" });
    await utilisateur.type(within(modale).getByLabelText(/Nom de l'exercice/), "2026-2027");
    await utilisateur.type(within(modale).getByLabelText("Premier jour de l'exercice"), "2026-04-01");
    await utilisateur.click(within(modale).getByRole("button", { name: "Proposer les périodes" }));
    await within(modale).findByLabelText("Fin de la période 2");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exercice" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Exercices financiers" });
    expect(within(tableau).getByRole("rowheader", { name: "2026-2027" })).toBeInTheDocument();
    expect(tableau).toHaveTextContent("Du 2026-04-01 au 2027-03-31");
    expect(analytique.exercices[0]?.periodes).toHaveLength(2);
    expect(analytique.strategies).toEqual(["TREIZE_PERIODES"]);
  });

  it("désigne la période qui laisse un trou après la précédente", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [{ id: "exe-1", nom: "2026-2027", periodes: [{ numero: 1, debut: "2026-04-01", fin: "2026-09-30" },
      { numero: 2, debut: "2026-10-03", fin: "2027-03-31" }] }];
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Corriger les périodes de l'exercice 2026-2027" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Corriger les périodes de l'exercice 2026-2027" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exercice" }));

    // Assert
    expect(await within(modale).findByText(/sans trou ni chevauchement/)).toBeInTheDocument();
    expect(within(modale).getByLabelText("Début de la période 2")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(container)).toEqual([]);
  });

  it("ajoute puis retire une période", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Définir un exercice" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Définir un exercice" });
    await utilisateur.click(within(modale).getByRole("button", { name: "Ajouter une période" }));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Retirer la dernière période" }));

    // Assert
    expect(within(modale).queryByLabelText("Début de la période 2")).not.toBeInTheDocument();
    expect(within(modale).getByRole("button", { name: "Retirer la dernière période" })).toBeDisabled();
  });

  it("signale une proposition sans premier jour", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Définir un exercice" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Définir un exercice" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Proposer les périodes" }));

    // Assert
    expect(await within(modale).findByLabelText("Premier jour de l'exercice")).toHaveAttribute("aria-invalid", "true");
  });

  it("remplace les périodes d'un exercice corrigé et ferme la modale", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exercices = [{ id: "exe-1", nom: "2026-2027", periodes: PROPOSITION }];
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Corriger les périodes de l'exercice 2026-2027" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Corriger les périodes de l'exercice 2026-2027" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exercice" }));

    // Assert
    await vi.waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(analytique.exercices.map((exercice) => exercice.id)).toEqual(["exe-1"]);
  });

  it("désigne le nom manquant d'un nouvel exercice", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Définir un exercice" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Définir un exercice" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exercice" }));

    // Assert
    expect(await within(modale).findByLabelText(/Nom de l'exercice/)).toHaveAttribute("aria-invalid", "true");
  });

  it("désigne le premier jour manquant d'une période", async () => {
    // Arrange
    const analytique = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/calendrier-financier", { analytique });
    await utilisateur.click(await screen.findByRole("button", { name: "Définir un exercice" }, { timeout: 5000 }));
    const modale = await screen.findByRole("dialog", { name: "Définir un exercice" });
    await utilisateur.type(within(modale).getByLabelText(/Nom de l'exercice/), "2026-2027");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer l'exercice" }));

    // Assert
    expect(await within(modale).findByLabelText("Début de la période 1")).toHaveAttribute("aria-invalid", "true");
  });

  it("signale l'échec de lecture du calendrier", async () => {
    // Arrange
    const analytique = memoire();
    analytique.calendrierIndisponible = true;

    // Act
    rendreRoute("/administration/calendrier-financier", { analytique });

    // Assert
    expect(await screen.findByRole("alert", {}, { timeout: 5000 })).toBeInTheDocument();
  });
});
