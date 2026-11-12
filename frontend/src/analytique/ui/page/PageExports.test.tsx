import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import { rendreRoute } from "../../../test/rendu";

describe("PageExports", () => {
  it("prépare une extraction dé-identifiée par défaut et remet le fichier", async () => {
    // Arrange
    const analytique = memoire();
    const clic = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => undefined);
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/exports", { analytique });
    await screen.findByRole("option", { name: "SARM — SARM" }, { timeout: 5000 });
    await utilisateur.selectOptions(screen.getByLabelText("Programme de surveillance"), "p-sarm");
    await utilisateur.selectOptions(screen.getByLabelText("Format"), "CSV");
    await utilisateur.type(screen.getByLabelText("Premier jour"), "2026-03-01");
    await utilisateur.type(screen.getByLabelText("Dernier jour"), "2026-03-31");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Exporter" }));

    // Assert
    expect(await screen.findByRole("status")).toHaveTextContent("Fichier cas.csv remis.");
    expect(analytique.exports).toEqual([{ programmeId: "p-sarm", installationId: "", debut: "2026-03-01", fin: "2026-03-31", format: "CSV",
      nominatif: false, motif: "" }]);
    expect(clic).toHaveBeenCalledOnce();
    expect(await violations(container)).toEqual([]);
    clic.mockRestore();
  });

  it("exige un motif pour l'export nominatif", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/exports", { analytique: memoire() });
    await screen.findByRole("option", { name: "HULL — Hôpital de Hull" }, { timeout: 5000 });
    await utilisateur.click(screen.getByLabelText("Export nominatif (permission requise)"));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Exporter" }));

    // Assert
    expect(await screen.findByText("Indiquez le motif de l'export nominatif (500 caractères au plus).")).toBeInTheDocument();
    expect(screen.getByRole("alert")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
