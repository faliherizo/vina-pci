import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { EvenementMemoire } from "../../../test/EvenementMemoire";
import { rendreRoute } from "../../../test/rendu";

const CHEMIN = "/administration/alertes-complication";

function memoire(): EvenementMemoire {
  const evenement = new EvenementMemoire();
  evenement.formulairesAlerte = [{ id: "f-dacd", code: "dacd", libelles: { "fr-CA": "Complication DACD" }, designe: false },
    { id: "f-iso", code: "iso", libelles: { "fr-CA": "Site opératoire" }, designe: true }];
  return evenement;
}

describe("PageAlertesComplication (ST-23, UI-72)", () => {
  it("désigne les formulaires cochés, remplace la désignation et le confirme, sans violation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const evenement = memoire();
    const rendu = rendreRoute(CHEMIN, { evenement });
    await utilisateur.click(await screen.findByLabelText("dacd — Complication DACD"));
    await utilisateur.click(screen.getByLabelText("iso — Site opératoire"));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer la désignation" }));

    // Assert
    expect(await screen.findByText("Désignation enregistrée.")).toBeInTheDocument();
    expect(evenement.formulairesAlerte.filter((formulaire) => formulaire.designe).map((formulaire) => formulaire.id)).toEqual(["f-dacd"]);
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("explique un refus sur les formulaires, sans violation", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const evenement = memoire();
    const rendu = rendreRoute(CHEMIN, { evenement });
    await screen.findByLabelText("iso — Site opératoire");
    evenement.formulairesAlerte = [];

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer la désignation" }));

    // Assert
    expect(await screen.findByText("Choisissez des formulaires publiés de votre organisation.")).toBeInTheDocument();
    expect(screen.getByRole("group", { name: "Formulaires qui déclenchent une alerte" })).toHaveAccessibleDescription(/formulaires publiés/);
    expect(await violations(rendu.container)).toEqual([]);
  });

  it("indique qu'aucun formulaire n'est publié", async () => {
    // Arrange
    const evenement = new EvenementMemoire();

    // Act
    rendreRoute(CHEMIN, { evenement });

    // Assert
    expect(await screen.findByText("Aucun formulaire publié.")).toBeInTheDocument();
  });

  it("explique une lecture refusée", async () => {
    // Arrange
    const evenement = memoire();
    evenement.alertesRefusees = true;

    // Act
    rendreRoute(CHEMIN, { evenement });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });

  it("explique un enregistrement impossible sans erreur de champ", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const evenement = memoire();
    rendreRoute(CHEMIN, { evenement });
    await screen.findByLabelText("iso — Site opératoire");
    evenement.designerAlertes = () => Promise.reject(new Error("réseau"));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Enregistrer la désignation" }));

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
  });
});
