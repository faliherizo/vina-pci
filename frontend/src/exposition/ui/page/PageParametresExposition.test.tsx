import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { memoire, PARAMETRES, PARAMETRES_AVEC_CHIRURGIENS } from "../../../test/ExpositionDonnees";
import { PARAMETRES_EXPOSITION_VIDES } from "../../../test/ExpositionMemoire";
import { rendreRoute } from "../../../test/rendu";

describe("PageParametresExposition", () => {
  it("présente le catalogue désigné et les modes", async () => {
    // Act
    const { container } = rendreRoute("/administration/expositions", { exposition: memoire() });

    // Assert
    expect(await screen.findByText("TYPES — Types d'exposition")).toBeInTheDocument();
    expect(screen.getByText("Jours-exposition")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("définit un mode par type en vigueur et retire un type non dénombré", async () => {
    // Arrange
    const exposition = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modes de dénombrement" }));
    const modale = screen.getByRole("dialog", { name: "Modes de dénombrement" });
    await utilisateur.selectOptions(within(modale).getByLabelText("VENTILATEUR — VENTILATEUR"), "");
    await utilisateur.selectOptions(within(modale).getByLabelText("INTERVENTION — INTERVENTION"), "EVENEMENTS");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer les modes" }));

    // Assert
    await waitFor(() => expect(exposition.parametres.denombrements).toEqual([{ typeId: "x-int", mode: "EVENEMENTS" }]));
  });

  it("désigne un autre catalogue, ce qui efface les modes", async () => {
    // Arrange
    const exposition = memoire();
    exposition.parametres = { ...PARAMETRES, catalogues: [...PARAMETRES.catalogues, { id: "k-2", code: "AUTRES", libelles: {} }] };
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier le catalogue" }));
    const modale = screen.getByRole("dialog", { name: "Catalogue des types d'exposition" });
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des types d'exposition"), "k-2");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le catalogue" }));

    // Assert
    await waitFor(() => expect(exposition.parametres.catalogueTypesId).toBe("k-2"));
    expect(exposition.parametres.denombrements).toEqual([]);
  });

  it("retire la désignation et invite à désigner des types", async () => {
    // Arrange
    const exposition = memoire();
    exposition.parametres = PARAMETRES_EXPOSITION_VIDES;
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier les modes de dénombrement" }));

    // Act
    const message = await screen.findByText("Désignez d'abord un catalogue de types en vigueur.");

    // Assert
    expect(message).toBeInTheDocument();
    expect(screen.getAllByText("Aucun").length).toBeGreaterThan(0);
  });

  it("annonce les refus et l'échec de lecture", async () => {
    // Arrange
    const exposition = memoire();
    exposition.designer = () => Promise.reject(new Error("refus"));
    exposition.definirDenombrements = () => Promise.reject(new Error("refus"));
    const enPanne = memoire();
    enPanne.lireParametres = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    const premier = rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier le catalogue" }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer le catalogue" }));

    // Assert
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));
    await utilisateur.click(screen.getByRole("button", { name: "Modifier les modes de dénombrement" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer les modes" }));
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));
    premier.unmount();
    rendreRoute("/administration/expositions", { exposition: enPanne });
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("présente et désigne le catalogue des chirurgiens dans une modale (ST-37)", async () => {
    // Arrange
    const exposition = memoire();
    exposition.parametres = PARAMETRES_AVEC_CHIRURGIENS;
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/administration/expositions", { exposition });
    expect(await screen.findByText("CHIRURGIENS — Chirurgiens")).toBeInTheDocument();
    await utilisateur.click(screen.getByRole("button", { name: "Modifier le catalogue des chirurgiens" }));
    const modale = screen.getByRole("dialog", { name: "Catalogue des chirurgiens" });
    expect(await violations(container)).toEqual([]);
    await utilisateur.selectOptions(within(modale).getByLabelText("Catalogue des chirurgiens"), "k-t");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le catalogue des chirurgiens" }));

    // Assert
    await waitFor(() => expect(exposition.parametres.catalogueChirurgiensId).toBe("k-t"));
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("retire la désignation des chirurgiens et annonce un refus", async () => {
    // Arrange
    const exposition = memoire();
    exposition.parametres = PARAMETRES_AVEC_CHIRURGIENS;
    const refuse = memoire();
    refuse.designerChirurgiens = () => Promise.reject(new Error("refus"));
    const utilisateur = userEvent.setup();
    const premier = rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier le catalogue des chirurgiens" }));
    await utilisateur.selectOptions(within(screen.getByRole("dialog")).getByLabelText("Catalogue des chirurgiens"), "");

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer le catalogue des chirurgiens" }));

    // Assert
    await waitFor(() => expect(exposition.parametres.catalogueChirurgiensId).toBeNull());
    premier.unmount();
    rendreRoute("/administration/expositions", { exposition: refuse });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier le catalogue des chirurgiens" }));
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Enregistrer le catalogue des chirurgiens" }));
    expect(await within(screen.getByRole("dialog")).findByRole("alert")).toBeInTheDocument();
  });

  it("enregistre l'absence de catalogue quand aucun n'est choisi", async () => {
    // Arrange
    const exposition = memoire();
    exposition.parametres = { ...PARAMETRES_EXPOSITION_VIDES, catalogues: PARAMETRES.catalogues };
    const utilisateur = userEvent.setup();
    rendreRoute("/administration/expositions", { exposition });
    await utilisateur.click(await screen.findByRole("button", { name: "Modifier le catalogue" }));
    const modale = screen.getByRole("dialog", { name: "Catalogue des types d'exposition" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Enregistrer le catalogue" }));

    // Assert
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(exposition.parametres.catalogueTypesId).toBeNull();
  });
});
