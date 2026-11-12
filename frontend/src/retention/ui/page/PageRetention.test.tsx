import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { PurgeConsignee } from "../../domaine/modele/Retention";
import { violations } from "../../../test/accessibilite";
import { RetentionMemoire } from "../../../test/RetentionMemoire";
import { rendreRoute } from "../../../test/rendu";

const purge = (rang: number): PurgeConsignee => ({ id: `p-${String(rang)}`, categorie: rang === 21 ? "NOTIFICATIONS" : "TRACES_MESSAGES",
  avant: "2026-10-13T03:00:00Z", detruites: rang * 10, executeeLe: "2026-11-12T03:00:00Z" });

function memoire(): RetentionMemoire {
  const retention = new RetentionMemoire();
  retention.durees = { TRACES_MESSAGES: 30 };
  retention.purges = Array.from({ length: 21 }, (_valeur, indice) => purge(21 - indice));
  return retention;
}

describe("PageRetention", () => {
  it("affiche les durées fixées et le registre des purges paginé", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/retention", { retention: memoire() });
    await screen.findByRole("table", { name: "Purges, de la plus récente à la plus ancienne" }, { timeout: 5000 });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));

    // Assert
    expect(await screen.findByRole("cell", { name: "10" })).toBeInTheDocument();
    expect(screen.queryByRole("cell", { name: "210" })).not.toBeInTheDocument();
    expect(screen.getByLabelText("Traces des messages HL7 traités")).toHaveValue("30");
    expect(screen.getByLabelText("Journal des consultations sensibles")).toHaveValue("");
    expect(screen.getByText("En jours, de 365 à 3650. Laissez vide pour conserver sans limite.")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("montre la catégorie et le nombre détruit d'une purge", async () => {
    // Act
    rendreRoute("/administration/retention", { retention: memoire() });

    // Assert
    const ligne = await screen.findByRole("row", { name: /Notifications envoyées ou en échec/ }, { timeout: 5000 });
    expect(within(ligne).getByRole("cell", { name: "210" })).toBeInTheDocument();
  });

  it("enregistre les durées saisies et retire celles laissées vides", async () => {
    // Arrange
    const retention = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/retention", { retention });
    await utilisateur.clear(await screen.findByLabelText("Traces des messages HL7 traités", {}, { timeout: 5000 }));
    await utilisateur.type(screen.getByLabelText("Journal des consultations sensibles"), " 730 ");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer les durées" }));

    // Assert
    expect(await screen.findByText("Durées enregistrées.")).toBeInTheDocument();
    expect(retention.durees).toEqual({ CONSULTATIONS_SENSIBLES: 730 });
  });

  it("signale sous le champ une durée hors bornes", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/retention", { retention: memoire() });
    await utilisateur.type(await screen.findByLabelText("Journal des consultations sensibles", {}, { timeout: 5000 }), "10");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer les durées" }));

    // Assert
    expect(await screen.findByText("Indiquez un nombre entier de jours compris dans les bornes de la catégorie.")).toBeInTheDocument();
    expect(screen.getByLabelText("Journal des consultations sensibles")).toHaveAttribute("aria-invalid", "true");
    expect(screen.getByLabelText("Notifications envoyées ou en échec")).toHaveAttribute("aria-invalid", "false");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un registre vide", async () => {
    // Act
    rendreRoute("/administration/retention", { retention: new RetentionMemoire() });

    // Assert
    expect(await screen.findByText("Aucune purge effectuée.", {}, { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce un refus de lecture", async () => {
    // Arrange
    const retention = new RetentionMemoire();
    retention.estRefuse = true;

    // Act
    rendreRoute("/administration/retention", { retention });

    // Assert
    expect(await screen.findAllByText("Vous n'avez pas la permission pour cette action.", {}, { timeout: 5000 })).toHaveLength(2);
  });
});
