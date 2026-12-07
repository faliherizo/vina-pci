import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { violations } from "../../../test/accessibilite";
import { ParcoursMemoire } from "../../../test/ParcoursMemoire";
import { rendreRoute } from "../../../test/rendu";
import type { RendezVousAttendu } from "../../domaine/modele/Parcours";

const CHEMIN = "/parcours/rendez-vous-attendus";
const ATTENDU: RendezVousAttendu = { id: "r-1", patientId: "p-1", installationId: "i-hull", debut: "2026-11-10T09:00:00", clinique: "CLIN-ORTHO" };

function memoire(attendus: RendezVousAttendu[]): ParcoursMemoire {
  const parcours = new ParcoursMemoire();
  parcours.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  parcours.attendus = attendus;
  return parcours;
}

function rendezVous(nombre: number): RendezVousAttendu[] {
  return Array.from({ length: nombre }, (_, rang) => ({ ...ATTENDU, id: `r-${String(rang)}` }));
}

describe("PageRendezVousAttendus (ST-51, UI-92)", () => {
  it("présente les porteurs attendus avec la clinique, l'installation et le lien vers la fiche, sans violation", async () => {
    // Arrange
    const parcours = memoire([ATTENDU]);

    // Act
    const { container } = rendreRoute(CHEMIN, { parcours });

    // Assert
    expect(await screen.findByText("1 porteur attendu.")).toBeInTheDocument();
    expect(screen.getByRole("heading", { level: 1, name: "Porteurs attendus en clinique" })).toBeInTheDocument();
    expect(screen.getByRole("table", { name: "Rendez-vous à venir, par date et heure" })).toBeInTheDocument();
    expect(await screen.findByRole("cell", { name: "HULL" })).toBeInTheDocument();
    expect(screen.getByRole("cell", { name: "CLIN-ORTHO" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: /fiche/i })).toHaveAttribute("href", "/patients/p-1");
    expect(await violations(container)).toEqual([]);
  });

  it("annonce une clinique non transmise et garde l'identifiant d'une installation inconnue", async () => {
    // Arrange
    const parcours = memoire([{ ...ATTENDU, installationId: "i-inconnue", clinique: null }]);

    // Act
    rendreRoute(CHEMIN, { parcours });

    // Assert
    expect(await screen.findByRole("cell", { name: "Clinique non transmise" })).toBeInTheDocument();
    expect(screen.getByRole("cell", { name: "i-inconnue" })).toBeInTheDocument();
  });

  it("garde l'identifiant de l'installation quand la liste des installations n'est pas lue", async () => {
    // Arrange
    const parcours = memoire([ATTENDU]);
    vi.spyOn(parcours, "listerInstallations").mockRejectedValue(new Error("indisponible"));

    // Act
    rendreRoute(CHEMIN, { parcours });

    // Assert
    expect(await screen.findByRole("cell", { name: "i-hull" })).toBeInTheDocument();
  });

  it("annonce l'absence de porteur attendu, sans tableau ni violation", async () => {
    // Act
    const { container } = rendreRoute(CHEMIN, { parcours: memoire([]) });

    // Assert
    expect(await screen.findByText("Aucun porteur attendu en clinique.")).toBeInTheDocument();
    expect(screen.queryByRole("table")).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("demande la page suivante au serveur", async () => {
    // Arrange
    const parcours = memoire(rendezVous(12));
    rendreRoute(CHEMIN, { parcours });
    await screen.findByText("12 porteurs attendus.");

    // Act
    await userEvent.setup().click(screen.getByRole("button", { name: /suivante/i }));

    // Assert
    expect(parcours.pagesAttendus.at(-1)).toBe(2);
  });

  it("signale l'échec de lecture, sans violation", async () => {
    // Arrange
    const parcours = memoire([]);
    vi.spyOn(parcours, "listerRendezVousAttendus").mockRejectedValue(new Error("indisponible"));

    // Act
    const { container } = rendreRoute(CHEMIN, { parcours });

    // Assert
    expect(await screen.findByRole("alert")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });
});
