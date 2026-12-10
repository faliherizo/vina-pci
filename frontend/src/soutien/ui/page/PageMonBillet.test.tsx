import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { rendreRoute } from "../../../test/rendu";
import { billetExemple, SoutienMemoire } from "../../../test/SoutienMemoire";

const MESSAGES = [{ auteur: "DEMANDEUR", texte: "Rien ne s'affiche.", envoyeLe: "2026-12-09T15:00:00.000Z" },
  { auteur: "EDITEUR", texte: "Pouvez-vous préciser l'écran ?", envoyeLe: "2026-12-09T16:00:00.000Z" }] as const;

function memoire(surcharges: Parameters<typeof billetExemple>[0] = {}): SoutienMemoire {
  const soutien = new SoutienMemoire();
  soutien.billets = [billetExemple({ statut: "EN_ATTENTE_DEMANDEUR", messages: MESSAGES, aCapture: true,
    consultationsCapture: [{ consulteeLe: "2026-12-09T17:00:00.000Z" }], ...surcharges })];
  return soutien;
}

describe("PageMonBillet (ST-68, CA-3)", () => {
  it("montre le fil (« Vous » et « Soutien de l'éditeur ») et les consultations de la capture", async () => {
    // Act
    const { container } = rendreRoute("/soutien/billets/b-1", { soutien: memoire() });

    // Assert
    const region = await screen.findByRole("region", { name: "Fil des messages" }, { timeout: 5000 });
    expect(within(region).getByText("Vous")).toBeInTheDocument();
    expect(within(region).getByText("Soutien de l'éditeur")).toBeInTheDocument();
    expect(screen.getByRole("region", { name: "Consultations de la capture" })).toHaveTextContent(/Capture consultée par le soutien le /);
    expect(screen.getByRole("region", { name: "La recherche ne répond plus" })).toHaveTextContent("En attente du demandeur");
    expect(await violations(container)).toEqual([]);
  });

  it("répond au soutien : le billet en attente repasse à « pris en charge »", async () => {
    // Arrange
    const soutien = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/soutien/billets/b-1", { soutien });
    await utilisateur.type(await screen.findByLabelText("Votre réponse", undefined, { timeout: 5000 }), "L'écran des patients.");

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Envoyer la réponse" }));

    // Assert
    expect(await within(screen.getByRole("region", { name: "Fil des messages" })).findByText("L'écran des patients.")).toBeInTheDocument();
    expect(soutien.billets[0]?.statut).toBe("PRIS_EN_CHARGE");
    expect(screen.getByLabelText("Votre réponse")).toHaveValue("");
  });

  it("refuse une réponse vide sans appel au serveur", async () => {
    // Arrange
    const soutien = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/soutien/billets/b-1", { soutien });
    await screen.findByLabelText("Votre réponse", undefined, { timeout: 5000 });

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Envoyer la réponse" }));

    // Assert
    expect(screen.getByLabelText("Votre réponse")).toHaveAccessibleDescription("Écrivez votre réponse avant de l'envoyer.");
    expect(soutien.billets[0]?.messages).toHaveLength(2);
    expect(await violations(container)).toEqual([]);
  });

  it("désactive la réponse d'un billet fermé", async () => {
    // Act
    rendreRoute("/soutien/billets/b-1", { soutien: memoire({ statut: "FERME" }) });

    // Assert
    expect(await screen.findByLabelText("Votre réponse", undefined, { timeout: 5000 })).toBeDisabled();
    expect(screen.getByRole("button", { name: "Envoyer la réponse" })).toBeDisabled();
    expect(screen.getAllByText("Ce billet est fermé : il ne reçoit plus de réponse.")).not.toHaveLength(0);
  });

  it("affiche sa capture à la demande, et annonce qu'aucune consultation n'a eu lieu", async () => {
    // Arrange
    const soutien = memoire({ consultationsCapture: [] });
    const utilisateur = userEvent.setup();
    rendreRoute("/soutien/billets/b-1", { soutien });
    expect(await screen.findByText("Le soutien n'a pas encore consulté votre capture.", undefined, { timeout: 5000 })).toBeInTheDocument();

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Afficher la capture" }));

    // Assert
    expect(await screen.findByRole("img", { name: "Capture de l'écran jointe au billet par le demandeur" })).toHaveAttribute("src",
      "data:image/png;base64,iVBORw0KGgo=");
  });

  it("n'offre ni capture ni consultations pour un billet sans capture, et annonce un fil vide", async () => {
    // Act
    rendreRoute("/soutien/billets/b-1", { soutien: memoire({ aCapture: false, messages: [] }) });

    // Assert
    expect(await screen.findByText("Aucune réponse pour l'instant.", undefined, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Afficher la capture" })).not.toBeInTheDocument();
  });

  it("annonce un billet introuvable (autre utilisateur ou autre tenant : 404)", async () => {
    // Act
    rendreRoute("/soutien/billets/b-404", { soutien: memoire() });

    // Assert
    expect(await screen.findByText("Ce billet est introuvable.", undefined, { timeout: 5000 })).toBeInTheDocument();
  });
});
