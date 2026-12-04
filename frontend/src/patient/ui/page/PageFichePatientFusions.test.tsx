import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { PatientMemoire } from "../../../test/PatientMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { FichePatient, FusionDossiers } from "../../domaine/modele/Patient";

const MOTIF = "Fusion erronée signalée par les archives";

function fiche(id: string): FichePatient {
  return { id, nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE", identifiants: [], sexeId: null };
}

const FUSION: FusionDossiers = {
  id: "f-1", survivantId: "p-1", absorbeId: "p-2", origine: "ADT A40 M1", appliqueeLe: "2026-11-02T13:31:00Z", active: true, defusion: null,
};

function patients(...fusions: FusionDossiers[]): PatientMemoire {
  const memoire = new PatientMemoire([fiche("p-1"), fiche("p-2"), fiche("p-3")]);
  memoire.fusionsDossiers = fusions;
  return memoire;
}

describe("PageFichePatient — fusions de dossiers (ST-38)", () => {
  it("annonce le dossier absorbé et renvoie au survivant, sans violation d'accessibilité", async () => {
    // Act
    const { container } = rendreRoute("/patients/p-2", { patients: patients(FUSION) });

    // Assert
    const note = await screen.findByRole("note");
    expect(within(note).getByRole("link", { name: "consulter le dossier survivant" })).toHaveAttribute("href", "/patients/p-1");
    expect(screen.getByText("Ce dossier a été absorbé par un autre dossier :")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("présente au survivant le dossier absorbé et l'origine de la fusion", async () => {
    // Act
    rendreRoute("/patients/p-1", { patients: patients(FUSION) });

    // Assert
    expect(await screen.findByRole("link", { name: "consulter le dossier absorbé" })).toHaveAttribute("href", "/patients/p-2");
    expect(screen.getByText(/origine : ADT A40 M1/)).toBeInTheDocument();
    expect(screen.queryByRole("note")).not.toBeInTheDocument();
  });

  it("indique qu'aucune fusion ne concerne le dossier", async () => {
    // Act
    rendreRoute("/patients/p-3", { patients: patients(FUSION) });

    // Assert
    expect(await screen.findByText("Aucune fusion pour ce dossier.")).toBeInTheDocument();
  });

  it("défait la fusion avec un motif puis affiche la trace de la défusion", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: patients(FUSION) });
    await utilisateur.click(await screen.findByRole("button", { name: "Défaire la fusion" }));
    const modale = screen.getByRole("dialog", { name: "Défaire la fusion de dossiers" });
    await utilisateur.type(within(modale).getByLabelText("Motif de la défusion"), MOTIF);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Défaire la fusion" }));

    // Assert
    expect(await screen.findByText(/motif : Fusion erronée signalée par les archives/)).toBeInTheDocument();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("signale sous le champ un motif trop court, modale ouverte sans violation d'accessibilité", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/patients/p-1", { patients: patients(FUSION) });
    await utilisateur.click(await screen.findByRole("button", { name: "Défaire la fusion" }));
    const modale = screen.getByRole("dialog", { name: "Défaire la fusion de dossiers" });
    await utilisateur.type(within(modale).getByLabelText("Motif de la défusion"), "bref");

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Défaire la fusion" }));

    // Assert
    expect(await within(modale).findByText("Le motif de la défusion doit compter de 5 à 500 caractères.")).toBeInTheDocument();
    expect(within(modale).getByLabelText("Motif de la défusion")).toHaveAttribute("aria-invalid", "true");
    expect(await violations(container)).toEqual([]);
  });

  it("traduit un refus du serveur dans la modale", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    const memoire = patients(FUSION);
    memoire.defusionner = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));
    rendreRoute("/patients/p-1", { patients: memoire });
    await utilisateur.click(await screen.findByRole("button", { name: "Défaire la fusion" }));
    const modale = screen.getByRole("dialog", { name: "Défaire la fusion de dossiers" });
    await utilisateur.type(within(modale).getByLabelText("Motif de la défusion"), MOTIF);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Défaire la fusion" }));

    // Assert
    expect(await within(modale).findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });

  it("referme la modale sans rien défaire", async () => {
    // Arrange
    const utilisateur = userEvent.setup();
    rendreRoute("/patients/p-1", { patients: patients(FUSION) });
    await utilisateur.click(await screen.findByRole("button", { name: "Défaire la fusion" }));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Défaire la fusion" })).toBeInTheDocument();
  });

  it("traduit une erreur de lecture des fusions", async () => {
    // Arrange
    const memoire = patients();
    memoire.fusions = () => Promise.reject(new ErreurApi(403, "commun.securite.acces-refuse"));

    // Act
    rendreRoute("/patients/p-1", { patients: memoire });

    // Assert
    expect(await screen.findByRole("alert")).toHaveTextContent("Vous n'avez pas la permission pour cette action.");
  });
});
