import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { violations } from "../../../test/accessibilite";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";
import { SessionFactice } from "../../../test/SessionFactice";
import { billetExemple, SoutienMemoire } from "../../../test/SoutienMemoire";
import type { Billet } from "../../domaine/modele/Billet";

function memoire(surcharges: Partial<Billet> = {}): SoutienMemoire {
  const billets = new SoutienMemoire();
  billets.billets = [billetExemple({ aCapture: true, messages: [{ auteur: "DEMANDEUR", texte: "Rien ne s'affiche.", envoyeLe: "2026-12-09T15:00:00.000Z" }],
    ...surcharges })];
  return billets;
}

const lecteur = () => new SessionFactice({ jeton: "j", locataire: "", portee: "plateforme", permissionsPlateforme: ["plateforme.soutien.lire"] });

describe("PageBilletPlateforme (ST-68, CA-4 à CA-6, UI-98)", () => {
  it("montre les métadonnées, le tenant, le demandeur et le fil (« Demandeur »)", async () => {
    // Act
    const { container } = rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: memoire() });

    // Assert
    const details = await screen.findByRole("region", { name: "La recherche ne répond plus" }, { timeout: 5000 });
    expect(details).toHaveTextContent("cisss-outaouais");
    expect(details).toHaveTextContent("developpeur-local");
    expect(details).toHaveTextContent("/patients");
    expect(within(screen.getByRole("region", { name: "Fil des messages" })).getByText("Demandeur")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("affiche la capture à la demande, après avoir averti que la consultation est consignée", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    expect(await screen.findByText(/L'affichage de la capture est consigné/, undefined, { timeout: 5000 })).toBeInTheDocument();
    expect(billets.lecturesCapture).toBe(0);

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Afficher la capture" }));

    // Assert
    expect(await screen.findByRole("img", { name: "Capture de l'écran jointe au billet par le demandeur" })).toBeInTheDocument();
    expect(billets.lecturesCapture).toBe(1);
    expect(screen.queryByRole("button", { name: "Afficher la capture" })).not.toBeInTheDocument();
    expect(await violations(container)).toEqual([]);
  });

  it("répond au demandeur et met le billet en attente de sa réponse", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.type(await screen.findByLabelText("Votre réponse", undefined, { timeout: 5000 }), "Quel navigateur ?");
    await utilisateur.click(screen.getByLabelText("Mettre le billet en attente du demandeur"));

    // Act
    await utilisateur.click(screen.getByRole("button", { name: "Envoyer la réponse" }));

    // Assert
    const fil = screen.getByRole("region", { name: "Fil des messages" });
    expect(await within(fil).findByText("Quel navigateur ?")).toBeInTheDocument();
    expect(within(fil).getByText("Soutien de l'éditeur")).toBeInTheDocument();
    expect(billets.billets[0]?.statut).toBe("EN_ATTENTE_DEMANDEUR");
  });

  it("reclasse la priorité après confirmation en modale", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Reclasser la priorité" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reclasser la priorité du billet" });
    expect(within(modale).getByRole("radio", { name: "P2 — Moyenne" })).toBeChecked();
    await utilisateur.click(within(modale).getByRole("radio", { name: "P1 — Haute" }));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Reclasser" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(billets.billets[0]?.priorite).toBe("P1");
    expect(await screen.findByRole("region", { name: "La recherche ne répond plus" })).toHaveTextContent("P1 — Haute");
  });

  it("passe le billet à « résolu » après confirmation, puis ne propose plus que la fermeture", async () => {
    // Arrange
    const billets = memoire({ statut: "PRIS_EN_CHARGE" });
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Marquer comme résolu" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Marquer le billet comme résolu ?" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Marquer comme résolu" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("button", { name: "Marquer comme résolu" })).not.toBeInTheDocument(); });
    expect(billets.billets[0]?.statut).toBe("RESOLU");
    expect(screen.getByRole("button", { name: "Fermer le billet" })).toBeInTheDocument();
  });

  it("annonce une transition refusée par le serveur (409) dans la modale, oubliée à l'annulation", async () => {
    // Arrange
    const billets = memoire({ statut: "PRIS_EN_CHARGE" });
    const utilisateur = userEvent.setup();
    const { container } = rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Fermer le billet" }, { timeout: 5000 }));
    billets.billets = [{ ...billets.billets[0] ?? billetExemple(), statut: "FERME" }];
    const modale = screen.getByRole("dialog", { name: "Fermer le billet ?" });
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer le billet" }));
    expect(await within(modale).findByText("Ce changement de statut n'est pas permis pour ce billet.")).toBeInTheDocument();
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Annuler" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("ferme la modale de reclassement sans rien changer", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Reclasser la priorité" }, { timeout: 5000 }));

    // Act
    await utilisateur.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(billets.billets[0]?.priorite).toBe("P2");
  });

  it("garde la priorité actuelle si aucune n'est cochée au reclassement", async () => {
    // Arrange
    const billets = memoire({ priorite: "P3" });
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Reclasser la priorité" }, { timeout: 5000 }));
    const modale = screen.getByRole("dialog", { name: "Reclasser la priorité du billet" });
    within(modale).getByRole<HTMLInputElement>("radio", { name: "P3 — Basse" }).checked = false;

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Reclasser" }));

    // Assert
    await waitFor(() => { expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    expect(billets.billets[0]?.priorite).toBe("P3");
  });

  it("annonce dans la modale un reclassement refusé par le serveur", async () => {
    // Arrange
    const billets = memoire();
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });
    await utilisateur.click(await screen.findByRole("button", { name: "Reclasser la priorité" }, { timeout: 5000 }));
    billets.billets = [];
    const modale = screen.getByRole("dialog", { name: "Reclasser la priorité du billet" });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Reclasser" }));

    // Assert
    expect(await within(modale).findByText("Ce billet est introuvable.")).toBeInTheDocument();
  });

  it("désactive la réponse d'un billet fermé et ne propose plus de statut", async () => {
    // Act
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: memoire({ statut: "FERME" }) });

    // Assert
    expect(await screen.findByLabelText("Votre réponse", undefined, { timeout: 5000 })).toBeDisabled();
    expect(screen.queryByLabelText("Mettre le billet en attente du demandeur")).not.toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Fermer le billet" })).not.toBeInTheDocument();
  });

  it("cache réponse, reclassement et statut sans plateforme.soutien.traiter", async () => {
    // Act
    rendreRoute("/plateforme/billets/b-1", { session: lecteur(), billetsPlateforme: memoire() });

    // Assert
    expect(await screen.findByRole("region", { name: "Fil des messages" }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: "Reclasser la priorité" })).not.toBeInTheDocument();
    expect(screen.queryByLabelText("Votre réponse")).not.toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Afficher la capture" })).toBeInTheDocument();
  });

  it("annonce un billet introuvable", async () => {
    // Act
    rendreRoute("/plateforme/billets/b-404", { session: sessionPlateforme(), billetsPlateforme: memoire() });

    // Assert
    expect(await screen.findByText("Ce billet est introuvable.", undefined, { timeout: 5000 })).toBeInTheDocument();
  });

  it("annonce une capture introuvable", async () => {
    // Arrange
    const billets = memoire();
    billets.capture = () => Promise.reject(new Error("panne"));
    const utilisateur = userEvent.setup();
    rendreRoute("/plateforme/billets/b-1", { session: sessionPlateforme(), billetsPlateforme: billets });

    // Act
    await utilisateur.click(await screen.findByRole("button", { name: "Afficher la capture" }, { timeout: 5000 }));

    // Assert
    expect(await screen.findByText("Une erreur inattendue s'est produite. Réessayez plus tard.")).toBeInTheDocument();
  });
});
