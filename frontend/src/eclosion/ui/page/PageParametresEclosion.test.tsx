import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire, PARAMETRES, valeur } from "../../../test/EclosionDonnees";
import { PARAMETRES_ECLOSION_VIDES } from "../../../test/EclosionMemoire";
import { rendreRoute } from "../../../test/rendu";

describe("PageParametresEclosion", () => {
  it("présente les catalogues désignés et les règles de signal", async () => {
    // Act
    const { container } = rendreRoute("/administration/eclosions", { eclosion: memoire() });

    // Assert
    expect(await screen.findByText("CATEGORIES — Catégories")).toBeInTheDocument();
    expect(screen.getAllByText("Aucun")).toHaveLength(3);
    expect(screen.getByText("GASTRO — GASTRO : 3 cas en 2 jours")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("désigne les catalogues", async () => {
    // Arrange
    const eclosion = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les catalogues" }));
    const modale = await screen.findByRole("dialog", { name: "Catalogues des éclosions" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des catégories d'éclosion"), "");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les catalogues" }));

    // Assert
    await waitFor(() => expect(eclosion.parametres.catalogueCategoriesId).toBeNull());
  });

  it("définit les règles de signal par programme", async () => {
    // Arrange
    const eclosion = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les règles de signal" }));
    const modale = await screen.findByRole("dialog", { name: "Règles de signal" });
    await utilisateur.clear(within(modale).getByLabelText("Seuil (nombre de cas)"));
    await utilisateur.type(within(modale).getByLabelText("Seuil (nombre de cas)"), "4");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les règles" }));

    // Assert
    await waitFor(() => expect(eclosion.parametres.regles).toEqual([{ programmeId: "g-gastro", seuil: 4, fenetreJours: 2 }]));
  });

  it("annonce une règle refusée et retire un programme sans seuil", async () => {
    // Arrange
    const eclosion = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les règles de signal" }));
    const modale = await screen.findByRole("dialog", { name: "Règles de signal" });
    await utilisateur.clear(within(modale).getByLabelText("Seuil (nombre de cas)"));
    await utilisateur.type(within(modale).getByLabelText("Seuil (nombre de cas)"), "1");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les règles" }));

    // Assert
    expect(await within(modale).findByText("Le seuil compte de 2 à 50 cas.")).toBeInTheDocument();
    await utilisateur.clear(within(modale).getByLabelText("Seuil (nombre de cas)"));
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les règles" }));
    await waitFor(() => expect(eclosion.parametres.regles).toEqual([]));
  });

  it("invite à désigner les programmes et signale l'échec de lecture", async () => {
    // Arrange
    const vide = memoire();
    vide.parametres = PARAMETRES_ECLOSION_VIDES;
    const enPanne = memoire();
    enPanne.lireParametres = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    const premier = rendreRoute("/administration/eclosions", { eclosion: vide });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les règles de signal" }));

    // Assert
    expect(await screen.findByText("Désignez d'abord le catalogue des programmes.")).toBeInTheDocument();
    expect(screen.getByText("Aucune règle de signal.")).toBeInTheDocument();
    premier.unmount();
    rendreRoute("/administration/eclosions", { eclosion: enPanne });
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(PARAMETRES.regles).toHaveLength(1);
  });

  it("désigne un catalogue jusque-là absent", async () => {
    // Arrange
    const eclosion = memoire();
    eclosion.parametres = { ...PARAMETRES_ECLOSION_VIDES, catalogues: PARAMETRES.catalogues };
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les catalogues" }));
    const modale = await screen.findByRole("dialog", { name: "Catalogues des éclosions" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des catégories d'éclosion"), "k-c");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les catalogues" }));

    // Assert
    await waitFor(() => expect(eclosion.parametres.catalogueCategoriesId).toBe("k-c"));
    expect(eclosion.parametres.catalogueProgrammesId).toBeNull();
  });

  it("propose une fenêtre de deux jours à un programme sans règle et annonce un refus inattendu", async () => {
    // Arrange
    const eclosion = memoire();
    eclosion.parametres = { ...PARAMETRES, programmes: [valeur("g-grippe", "GRIPPE")], regles: [] };
    eclosion.definirRegles = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les règles de signal" }));
    const modale = await screen.findByRole("dialog", { name: "Règles de signal" });
    expect(within(modale).getByLabelText("Fenêtre (jours)")).toHaveValue(2);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les règles" }));

    // Assert
    expect(await within(modale).findByRole("alert")).toBeInTheDocument();
  });

  it("annonce une désignation refusée", async () => {
    // Arrange
    const eclosion = memoire();
    eclosion.designer = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/eclosions", { eclosion });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les catalogues" }));
    const modale = await screen.findByRole("dialog", { name: "Catalogues des éclosions" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les catalogues" }));

    // Assert
    expect(await within(modale).findByRole("alert")).toBeInTheDocument();
  });
});
