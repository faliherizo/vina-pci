import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import type { Avis } from "../../domaine/modele/Avis";
import { violations } from "../../../test/accessibilite";
import { AvisMemoire } from "../../../test/AvisMemoire";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";

const ALERTE: Avis = { id: "a-1", type: "ALERTE_PORTEUR", chemin: "/alertes", emisLe: "2026-12-04T14:00:00Z", lu: false };
const EXCEPTION: Avis = { id: "a-2", type: "MESSAGE_EN_EXCEPTION", chemin: "/integration/messages", emisLe: "2026-12-04T13:00:00Z",
  lu: true };

describe("PageAvis", () => {
  it("liste les avis avec leur état et un lien vers la vue", async () => {
    // Act
    const { container } = rendreRoute("/avis", { avis: new AvisMemoire([ALERTE, EXCEPTION]) });

    // Assert
    expect(await screen.findByRole("link", { name: "Consulter : Nouvelle alerte de porteur" }, { timeout: 5000 }))
      .toHaveAttribute("href", "/alertes");
    expect(screen.getByText("(non lu)")).toBeInTheDocument();
    expect(screen.getByText("(lu)")).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Marquer comme lu : Message d'interface en exception" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("marque un avis comme lu et met le compteur de l'en-tête à jour", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/avis", { avis: new AvisMemoire([ALERTE, EXCEPTION]) });
    const bouton = await screen.findByRole("button", { name: "Marquer comme lu : Nouvelle alerte de porteur" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("link", { name: "Avis : aucun non lu" })).toBeInTheDocument();
    expect(screen.getAllByText("(lu)")).toHaveLength(2);
  });

  it("marque tous les avis comme lus", async () => {
    // Arrange
    const avis = new AvisMemoire([ALERTE, { ...ALERTE, id: "a-3" }]);
    const utilisateur = userEvent.setup();
    rendreRoute("/avis", { avis });
    const bouton = await screen.findByRole("button", { name: "Tout marquer comme lu" }, { timeout: 5000 });

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("link", { name: "Avis : aucun non lu" })).toBeInTheDocument();
    expect(avis.avis.every((un) => un.lu)).toBe(true);
  });

  it("signale un avis devenu introuvable", async () => {
    // Arrange
    const avis = new AvisMemoire([ALERTE]);
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/avis", { avis });
    const bouton = await screen.findByRole("button", { name: "Marquer comme lu : Nouvelle alerte de porteur" }, { timeout: 5000 });
    avis.avis = [];

    // Act
    await utilisateur.click(bouton);

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("dit qu'il n'y a aucun avis", async () => {
    // Act
    const { container } = rendreRoute("/avis");

    // Assert
    expect(await screen.findByText("Aucun avis pour vous.", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Tout marquer comme lu" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("signale un échec de lecture de la liste", async () => {
    // Arrange
    const avis = new AvisMemoire([ALERTE]);
    avis.lister = () => Promise.reject(new Error("réseau"));

    // Act
    rendreRoute("/avis", { avis });

    // Assert
    expect(await screen.findByRole("alert", {}, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Tout marquer comme lu" })).not.toBeInTheDocument();
  });

  it("garde la liste paginée au-delà de 20 avis", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const plusieurs = Array.from({ length: 21 }, (_valeur, rang) => ({ ...EXCEPTION, id: `a-${String(rang)}`,
      type: rang === 20 ? "COMPLICATION" : "MESSAGE_EN_EXCEPTION" }));
    rendreRoute("/avis", { avis: new AvisMemoire(plusieurs) });
    const suivante = await screen.findByRole("button", { name: "Page suivante" }, { timeout: 5000 });

    // Act
    await utilisateur.click(suivante);

    // Assert
    expect(await screen.findByRole("link", { name: "Consulter : Complication saisie" })).toBeInTheDocument();
  });
});

describe("IndicateurAvis", () => {
  it("annonce le nombre de non lus et affiche 99+ au-delà de 99", async () => {
    // Arrange
    const nombreux = Array.from({ length: 120 }, (_valeur, rang) => ({ ...ALERTE, id: `a-${String(rang)}` }));

    // Act
    rendreRoute("/aide", { avis: new AvisMemoire(nombreux) });

    // Assert
    const lien = await screen.findByRole("link", { name: "Avis : 120 non lus" }, { timeout: 5000 });
    expect(lien).toHaveAttribute("href", "/avis");
    expect(lien).toHaveTextContent("99+");
  });

  it("emploie le singulier pour un seul avis non lu", async () => {
    // Act
    rendreRoute("/aide", { avis: new AvisMemoire([ALERTE]) });

    // Assert
    expect(await screen.findByRole("link", { name: "Avis : 1 non lu" }, { timeout: 5000 })).toHaveTextContent("1");
  });

  it("n'apparaît pas dans la console de l'éditeur", async () => {
    // Act
    rendreRoute("/plateforme/offres", { session: sessionPlateforme(), avis: new AvisMemoire([ALERTE]) });

    // Assert
    expect(await screen.findByRole("heading", { level: 1 }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: /^Avis/ })).not.toBeInTheDocument();
  });
});
