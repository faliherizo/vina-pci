import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire } from "../../../test/AnalytiqueDonnees";
import { rendreRoute } from "../../../test/rendu";

async function saisirPeriode(utilisateur: ReturnType<typeof userEvent.setup>, zone: HTMLElement): Promise<void> {
  await utilisateur.type(within(zone).getByLabelText("Premier jour"), "2026-03-01");
  await utilisateur.type(within(zone).getByLabelText("Dernier jour"), "2026-03-31");
}

describe("PageRapports", () => {
  it("calcule le taux d'un indicateur avec sa définition, sa version, son périmètre et sa période", async () => {
    // Arrange
    const analytique = memoire();
    analytique.resultat = { numerateur: 2, denominateur: 22, valeur: 90.91 };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await saisirPeriode(utilisateur, formulaire);

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Assert
    const resultat = await screen.findByRole("region", { name: "sarm-1000 — SARM nosocomial" });
    expect(resultat).toHaveTextContent("90.91 pour 1000");
    expect(resultat).toHaveTextContent("HULL — Hôpital de Hull");
    expect(resultat).toHaveTextContent("Du 2026-03-01 au 2026-03-31");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce un taux non calculable et exporte le résultat dans le format choisi", async () => {
    // Arrange
    const analytique = memoire();
    const clic = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => undefined);
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Exporter en PPTX" }));

    // Assert
    expect(screen.getByText("Non calculable : le dénominateur est nul.")).toBeInTheDocument();
    await vi.waitFor(() => { expect(clic).toHaveBeenCalledOnce(); });
    expect(analytique.exports).toEqual([{ demande: { indicateurId: "ind-sarm", installationId: "i-hull", debut: "", fin: "" }, format: "PPTX" }]);
    clic.mockRestore();
  });

  it("signale l'échec d'un export de résultat", async () => {
    // Arrange
    const analytique = memoire();
    analytique.exporterResultat = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });
    await within(formulaire).findByRole("option", { name: "sarm-1000 — SARM nosocomial" });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Indicateur"), "ind-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Installation"), "i-hull");
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Exporter en CSV" }));

    // Assert
    expect(await within(screen.getByRole("region", { name: "sarm-1000 — SARM nosocomial" })).findByRole("alert")).toBeInTheDocument();
  });

  it("signale l'installation manquante sur son champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique: memoire() });
    const formulaire = await screen.findByRole("form", { name: "Taux d'un indicateur" }, { timeout: 5000 });

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Calculer" }));

    // Assert
    expect(await within(formulaire).findByText("Choisissez l'installation.")).toBeInTheDocument();
  });

  it("trace la courbe hebdomadaire et la ventilation par installation", async () => {
    // Arrange
    const analytique = memoire();
    analytique.courbe = { programmeId: "p-sarm", granularite: "SEMAINE", points: [{ debut: "2026-03-01", cas: 1 },
      { debut: "2026-03-08", cas: 0 }], ventilation: [{ installationId: "i-hull", cas: 1 }, { installationId: "i-inconnue", cas: 1 }] };
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Pas"), "SEMAINE");
    await saisirPeriode(utilisateur, formulaire);

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    const points = await screen.findByRole("table", { name: "Cas par pas de la période" });
    expect(within(points).getByRole("row", { name: "2026-03-08 0" })).toBeInTheDocument();
    const ventilation = screen.getByRole("table", { name: "Cas par installation" });
    expect(within(ventilation).getByRole("row", { name: "HULL — Hôpital de Hull 1" })).toBeInTheDocument();
    expect(within(ventilation).getByRole("row", { name: "i-inconnue 1" })).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("annonce une courbe sans cas et l'erreur de programme", async () => {
    // Arrange
    const analytique = memoire();
    analytique.courbe = { programmeId: "p-sarm", granularite: "JOUR", points: [{ debut: "2026-03-01", cas: 0 }], ventilation: [] };
    const utilisateur = userEvent.setup();
    rendreRoute("/analytique/rapports", { analytique });
    const formulaire = await screen.findByRole("form", { name: "Courbe épidémique" }, { timeout: 5000 });
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));
    await within(formulaire).findByText("Choisissez le programme de surveillance.");
    await utilisateur.selectOptions(within(formulaire).getByLabelText("Programme de surveillance"), "p-sarm");

    // Act
    await utilisateur.click(within(formulaire).getByRole("button", { name: "Tracer la courbe" }));

    // Assert
    expect(await screen.findByText("Aucun cas sur la période.")).toBeInTheDocument();
  });

  it("signale l'échec de lecture des paramètres et des indicateurs", async () => {
    // Arrange
    const analytique = memoire();
    analytique.lireParametres = () => Promise.reject(new Error("panne"));
    analytique.listerIndicateurs = () => Promise.reject(new Error("panne"));

    // Act
    rendreRoute("/analytique/rapports", { analytique });

    // Assert
    expect(await screen.findAllByRole("alert", {}, { timeout: 5000 })).toHaveLength(2);
  });
});
