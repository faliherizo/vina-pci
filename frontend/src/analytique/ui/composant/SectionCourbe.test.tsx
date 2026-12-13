import { fireEvent, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import type { AnalytiqueMemoire } from "../../../test/AnalytiqueMemoire";
import { rendreRoute } from "../../../test/rendu";

type Utilisateur = ReturnType<typeof userEvent.setup>;

const GATINEAU = { id: "i-gat", code: "GAT", nom: "Hôpital de Gatineau" };

/** Programme, mode de comparaison, période de mars et pas hebdomadaire saisis dans le formulaire de la courbe. */
async function preparer(utilisateur: Utilisateur, mode: string): Promise<HTMLElement> {
  const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
  await within(formulaire).findByRole("option", { name: "SARM — SARM" });
  await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");
  await utilisateur.selectOptions(within(formulaire).getByLabelText("Comparer avec"), mode);
  await utilisateur.type(within(formulaire).getByLabelText("Premier jour"), "2026-03-01");
  await utilisateur.type(within(formulaire).getByLabelText("Dernier jour"), "2026-03-14");
  await utilisateur.selectOptions(within(formulaire).getByLabelText("Pas"), "SEMAINE");
  return formulaire;
}

function analytiqueComparee(): AnalytiqueMemoire {
  const analytique = memoire();
  analytique.installations = [...analytique.installations, GATINEAU];
  analytique.courbe = { programmeId: "p-sarm", granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 1 }], ventilation: [] };
  analytique.comparaison = { programmeId: "p-sarm", mode: "ANNEE_PRECEDENTE", granularite: "SEMAINE", series: [
    { installationId: "i-hull", debut: "2026-03-01", fin: "2026-03-14", points: [{ debut: "2026-03-01", cas: 1 }, { debut: "2026-03-08", cas: 0 }] },
    { installationId: "i-gat", debut: "2025-03-01", fin: "2025-03-14", points: [{ debut: "2025-03-01", cas: 2 }, { debut: "2025-03-08", cas: 3 }] },
  ] };
  return analytique;
}

describe("SectionCourbe — comparaisons du serveur (ST-35)", () => {
  it("superpose la même période de l'année précédente, alignée par rang, avec sa légende textuelle", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "ANNEE_PRECEDENTE");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Courbes comparées, pas alignés par rang" });
    expect(within(tableau).getByRole("columnheader", { name: "Du 2025-03-01 au 2025-03-14" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "2026-03-01 1 2" })).toBeInTheDocument();
    expect(within(tableau).getByRole("row", { name: "2026-03-08 0 3" })).toBeInTheDocument();
    expect(screen.getByText("Du 2026-03-01 au 2026-03-14", { selector: "li" })).toBeInTheDocument();
    expect(analytique.comparaisons).toEqual([{ programmeId: "p-sarm", mode: "ANNEE_PRECEDENTE", installations: ["i-hull"],
      debut: "2026-03-01", fin: "2026-03-14", granularite: "SEMAINE" }]);
    expect(await violations(container)).toEqual([]);
  });

  it("compare l'année précédente sur toute la portée quand aucune installation n'est choisie", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "ANNEE_PRECEDENTE");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    await screen.findByRole("table", { name: "Courbes comparées, pas alignés par rang" });
    expect(analytique.comparaisons.map((demande) => demande.installations)).toEqual([[]]);
  });

  it("trace une courbe par installation cochée, nommée par son code et son nom", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "INSTALLATIONS");
    const groupe = within(formulaire).getByRole("group", { name: "Installations comparées (de 2 à 50)" });
    await utilisateur.click(within(groupe).getByRole("checkbox", { name: "HULL — Hôpital de Hull" }));
    await utilisateur.click(within(groupe).getByRole("checkbox", { name: "GAT — Hôpital de Gatineau" }));

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Courbes comparées, pas alignés par rang" });
    expect(within(tableau).getAllByRole("columnheader").map((entete) => entete.textContent)).toEqual(["Pas de la période demandée",
      "HULL — Hôpital de Hull", "GAT — Hôpital de Gatineau"]);
    expect(within(formulaire).queryByLabelText("Installation")).not.toBeInTheDocument();
    expect(analytique.comparaisons.map((demande) => demande.installations)).toEqual([["i-hull", "i-gat"]]);
    expect(await violations(container)).toEqual([]);
  });

  it("relie au groupe d'installations le refus d'une seule installation cochée", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "INSTALLATIONS");
    await utilisateur.click(within(formulaire).getByRole("checkbox", { name: "HULL — Hôpital de Hull" }));

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const groupe = within(formulaire).getByRole("group", { name: "Installations comparées (de 2 à 50)" });
    expect(await within(groupe).findByText("Choisissez de 2 à 50 installations à comparer.")).toBeInTheDocument();
    expect(groupe).toHaveAccessibleDescription("Choisissez de 2 à 50 installations à comparer.");
    expect(screen.queryByRole("table", { name: "Courbes comparées, pas alignés par rang" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("ne demande aucune comparaison au serveur après un retour à « Aucune comparaison »", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "INSTALLATIONS");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Comparer avec"), "AUCUNE");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    await screen.findByRole("table", { name: "Cas par pas de la période" });
    expect(analytique.comparaisons).toEqual([]);
    expect(within(formulaire).getByLabelText("Installation")).toBeInTheDocument();
  });

  it("laisse vides les cellules d'une série plus courte que les autres", async () => {
    // Arrange
    const analytique = analytiqueComparee();
    analytique.comparaison = { ...analytique.comparaison, series: [
      { installationId: "i-hull", debut: "2026-03-01", fin: "2026-03-14", points: [{ debut: "2026-03-01", cas: 1 }] },
      { installationId: "i-gat", debut: "2025-03-01", fin: "2025-03-14", points: [{ debut: "2025-03-01", cas: 2 }, { debut: "2025-03-08", cas: 3 }] },
    ] };
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await preparer(utilisateur, "ANNEE_PRECEDENTE");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const tableau = await screen.findByRole("table", { name: "Courbes comparées, pas alignés par rang" });
    expect(within(tableau).getAllByRole("row").map((rangee) => rangee.textContent)).toEqual([
      "Pas de la période demandéeDu 2026-03-01 au 2026-03-14Du 2025-03-01 au 2025-03-14", "2026-03-0112", "3"]);
  });

  it("revient à « Aucune comparaison » sur un choix inconnu", async () => {
    // Arrange
    rendreRoute("/analytique/rapports", { analytique: analytiqueComparee() });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    const mode = within(formulaire).getByLabelText("Comparer avec");

    // Act
    fireEvent.change(mode, { target: { value: "INCONNU" } });

    // Assert
    expect(mode).toHaveValue("AUCUNE");
    expect(within(formulaire).getByLabelText("Installation")).toBeInTheDocument();
  });
});
