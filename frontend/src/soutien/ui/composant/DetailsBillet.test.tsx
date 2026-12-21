import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import type { Billet } from "../../domaine/modele/Billet";
import { rendreAvecTraductions } from "../../../test/rendu";
import { DetailsBillet } from "./DetailsBillet";

const BILLET: Billet = {
  id: "b1", titre: "Recherche bloquée", priorite: "P1", statut: "NOUVEAU", creeLe: "2026-12-01T14:00:00Z",
  echeance: "2026-12-01T18:00:00Z", estEnRetard: true, locataireCode: "CISSS-OUT", description: "La recherche ne répond plus.",
  ecran: "/patients", demandeur: "Infirmière PCI", echeancePriseEnCharge: "2026-12-01T18:00:00Z",
  echeanceResolution: "2026-12-03T14:00:00Z", prisEnChargeLe: null, resoluLe: null, aCapture: false, messages: [], consultationsCapture: [],
};

const METADONNEES = ["Priorité", "Statut", "Écran signalé", "Créé le", "Échéance de l'étape en cours", "Échéance de prise en charge",
  "Échéance de résolution", "Pris en charge le", "Résolu le"];

function valeurDe(terme: string): string | null | undefined {
  return screen.getByText(terme, { selector: "dt" }).nextElementSibling?.textContent;
}

describe("DetailsBillet (ST-68, CA-2, annexe 5)", () => {
  it("montre à l'éditeur le tenant et le demandeur avant les métadonnées, dans l'ordre de l'annexe 5", () => {
    // Act
    rendreAvecTraductions(<DetailsBillet billet={BILLET} avecOrigine />);

    // Assert
    expect(screen.getAllByRole("term").map((terme) => terme.textContent)).toEqual(["Tenant", "Demandeur", ...METADONNEES]);
    expect(valeurDe("Tenant")).toBe("CISSS-OUT");
    expect(valeurDe("Demandeur")).toBe("Infirmière PCI");
    expect(valeurDe("Écran signalé")).toBe("/patients");
    expect(valeurDe("Priorité")).toBe("P1 — Haute");
    expect(valeurDe("Échéance de l'étape en cours")).toContain("En retard");
    expect(valeurDe("Résolu le")).toBe("—");
  });

  it("cache le tenant et le demandeur au demandeur lui-même", () => {
    // Act
    rendreAvecTraductions(<DetailsBillet billet={{ ...BILLET, locataireCode: null }} avecOrigine={false} />);

    // Assert
    expect(screen.getAllByRole("term").map((terme) => terme.textContent)).toEqual(METADONNEES);
  });

  it("écrit un tiret pour un tenant inconnu de l'éditeur", () => {
    // Act
    rendreAvecTraductions(<DetailsBillet billet={{ ...BILLET, locataireCode: null }} avecOrigine />);

    // Assert
    expect(valeurDe("Tenant")).toBe("—");
  });
});
