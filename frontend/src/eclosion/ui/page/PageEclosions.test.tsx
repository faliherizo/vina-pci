import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { fiche, memoire } from "../../../test/EclosionDonnees";
import { rendreRoute } from "../../../test/rendu";

describe("PageEclosions", () => {
  it("liste le registre et les signaux sans créer d'éclosion", async () => {
    // Arrange
    const eclosion = memoire(fiche("e-1", "ECL-1"), { ...fiche("e-2", "ECL-2", "2026-03-10"), eclosion: { ...fiche("e-2", "ECL-2",
      "2026-03-10").eclosion, agentId: "a-noro", lieux: ["i-inconnue"] } });
    eclosion.signaux = [{ programmeId: "g-gastro", seuil: 3, fenetreJours: 2, installationId: "i-hull", cas: ["k-1", "k-2", "k-3"] }];

    // Act
    const { container } = rendreRoute("/eclosions", { eclosion });

    // Assert
    const tableau = await screen.findByRole("table", { name: "Registre des éclosions" });
    expect(within(tableau).getByRole("link", { name: "ECL-1" })).toHaveAttribute("href", "/eclosions/e-1");
    expect(within(tableau).getByRole("cell", { name: "Agent non identifié" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "NOROVIRUS — NOROVIRUS" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "i-inconnue" })).toBeInTheDocument();
    expect(within(tableau).getByRole("cell", { name: "Du 2026-03-01 au 2026-03-10" })).toBeInTheDocument();
    expect(screen.getByText("3 cas GASTRO — GASTRO à HULL en 2 jours")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("ouvre une éclosion depuis un signal, lieu proposé, puis mène à sa fiche", async () => {
    // Arrange
    const eclosion = memoire();
    eclosion.signaux = [{ programmeId: "g-gastro", seuil: 3, fenetreJours: 2, installationId: "i-hull", cas: ["k-1", "k-2", "k-3"] }];
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Ouvrir une éclosion pour GASTRO — GASTRO à HULL" }));
    const modale = await screen.findByRole("dialog", { name: "Ouvrir une éclosion" });
    await utilisateur.type(within(modale).getByLabelText("Numéro"), "ECL-2026-001");
    await utilisateur.selectOptions(within(modale).getByLabelText("Catégorie"), "c-cd");
    await utilisateur.type(within(modale).getByLabelText("Date de début"), "2026-03-01");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Ouvrir l'éclosion" }));

    // Assert
    expect(await screen.findByRole("heading", { name: "Éclosion ECL-2026-001" })).toBeInTheDocument();
    expect(eclosion.fiches[0]?.eclosion.lieux).toEqual(["i-hull"]);
  });

  it("signale un numéro manquant sur son champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions", { eclosion: memoire() });
    await utilisateur.click(await screen.findByRole("button", { name: "Ouvrir une éclosion" }));
    const modale = await screen.findByRole("dialog", { name: "Ouvrir une éclosion" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Ouvrir l'éclosion" }));

    // Assert
    expect(await within(modale).findByText("Indiquez le numéro de l'éclosion.")).toBeInTheDocument();
    expect(within(modale).getByLabelText("Numéro")).toHaveAttribute("aria-invalid", "true");
  });

  it("filtre les éclosions ouvertes et pagine le registre", async () => {
    // Arrange
    const eclosion = memoire(...Array.from({ length: 11 }, (_, rang) => fiche(`e-${String(rang)}`, `ECL-${String(rang)}`)),
      fiche("e-close", "ECL-CLOSE", "2026-03-10"));
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions", { eclosion });
    await screen.findByRole("table", { name: "Registre des éclosions" });

    // Act
    await utilisateur.click(screen.getByRole("checkbox", { name: "Éclosions ouvertes seulement" }));

    // Assert
    expect(await screen.findByText("Page 1 sur 2")).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Page suivante" }));
    expect(await screen.findByRole("link", { name: "ECL-10" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "ECL-CLOSE" })).not.toBeInTheDocument();
  });

  it("indique un registre vide, sans signal", async () => {
    // Act
    rendreRoute("/eclosions", { eclosion: memoire() });

    // Assert
    expect(await screen.findByText("Aucune éclosion.")).toBeInTheDocument();
    expect(screen.getByText("Aucun regroupement à investiguer.")).toBeInTheDocument();
  });

  it("signale l'échec des paramètres, du registre et des signaux", async () => {
    // Arrange
    const sansParametres = memoire();
    sansParametres.lireParametres = () => Promise.reject(new Error("panne"));
    const sansRegistre = memoire();
    sansRegistre.listerEclosions = () => Promise.reject(new Error("panne"));
    sansRegistre.listerSignaux = () => Promise.reject(new Error("panne"));

    // Act
    const premier = rendreRoute("/eclosions", { eclosion: sansParametres });

    // Assert
    expect(await within(premier.container).findByRole("alert")).toBeInTheDocument();
    premier.unmount();
    rendreRoute("/eclosions", { eclosion: sansRegistre });
    await waitFor(() => expect(screen.getAllByRole("alert")).toHaveLength(2));
  });

  it("ferme la modale d'ouverture et signale l'absence d'installation et de mesure", async () => {
    // Arrange
    const eclosion = memoire();
    eclosion.installations = [];
    eclosion.parametres = { ...eclosion.parametres, mesures: [] };
    const utilisateur = userEvent.setup();
    rendreRoute("/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Ouvrir une éclosion" }));
    const modale = await screen.findByRole("dialog", { name: "Ouvrir une éclosion" });
    expect(within(modale).getByText("Aucune installation dans votre portée.")).toBeInTheDocument();
    expect(within(modale).getByText("Aucune valeur en vigueur dans le catalogue désigné.")).toBeInTheDocument();

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
  });
});
