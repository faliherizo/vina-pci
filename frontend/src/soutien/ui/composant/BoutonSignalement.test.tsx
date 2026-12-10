import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { violations } from "../../../test/accessibilite";
import { rendreRoute, sessionPlateforme } from "../../../test/rendu";
import { CaptureEcranFactice, SoutienMemoire } from "../../../test/SoutienMemoire";

const BOUTON = "Signaler un problème";

async function ouvrir(chemin = "/aide", options: Parameters<typeof rendreRoute>[1] = {}) {
  const utilisateur = userEvent.setup();
  const rendu = rendreRoute(chemin, options);
  await utilisateur.click(await screen.findByRole("button", { name: BOUTON }, { timeout: 5000 }));
  const modale = await screen.findByRole("dialog", { name: "Signaler un problème" });
  return { utilisateur, modale, ...rendu };
}

describe("BoutonSignalement (ST-68, CA-1 et CA-7, UI-95)", () => {
  it("capture l'écran avant d'ouvrir la modale, montre l'aperçu et envoie le billet de la page courante", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    const captureEcran = new CaptureEcranFactice();
    const { utilisateur, modale, container } = await ouvrir("/aide?recherche=x", { soutien, captureEcran });
    expect(captureEcran.captures).toBe(1);
    expect(within(modale).getByRole("img", { name: /Aperçu de la capture de l'écran courant/ })).toHaveAttribute("src",
      "data:image/png;base64,iVBORw0KGgo=");
    await utilisateur.type(within(modale).getByLabelText("Titre"), "Recherche bloquée");
    await utilisateur.click(within(modale).getByRole("radio", { name: "P1 — Haute" }));
    await utilisateur.type(within(modale).getByLabelText("Description du problème"), "La recherche ne répond plus.");
    await utilisateur.click(within(modale).getByLabelText(/J'accepte que ce billet soit envoyé/));
    await utilisateur.click(within(modale).getByLabelText(/J'atteste que la capture ne montre aucun renseignement de santé/));
    expect(await violations(container)).toEqual([]);

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Envoyer le billet" }));

    // Assert
    expect(await screen.findByRole("status")).toHaveTextContent("Votre billet a été envoyé au soutien de l'éditeur.");
    expect(soutien.dernierSignalement).toMatchObject({ titre: "Recherche bloquée", priorite: "P1", ecran: "/aide",
      capture: { base64: "iVBORw0KGgo=", type: "image/png" }, consentementEnvoi: true, attestationCapture: true });
    expect(screen.getByRole("link", { name: "Voir le billet" })).toHaveAttribute("href", "/soutien/billets/b-1");
  });

  it("décrit chaque priorité par la catégorisation et les délais de l'annexe 5", async () => {
    // Act
    const { modale } = await ouvrir();

    // Assert
    expect(within(modale).getByRole("radio", { name: "P1 — Haute" })).toHaveAccessibleDescription(
      "Empêche d'utiliser l'application, sans contournement. Prise en charge : 4 heures ; résolution : 1 jour ouvrable.");
    expect(within(modale).getByRole("radio", { name: "P4 — Information" })).toHaveAccessibleDescription(
      "Demande d'information ou commentaire. Prise en charge : 5 jours ouvrables ; résolution : 10 jours ouvrables.");
  });

  it("signale toutes les erreurs de saisie en une fois, sans appel au serveur", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    const { utilisateur, modale, container } = await ouvrir("/aide", { soutien });

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Envoyer le billet" }));

    // Assert
    expect(within(modale).getByLabelText("Titre")).toHaveAccessibleDescription("Donnez un titre au problème.");
    expect(within(modale).getByRole("group", { name: "Priorité" })).toHaveAttribute("aria-invalid", "true");
    expect(within(modale).getByText("Choisissez une priorité de P1 à P4.")).toBeInTheDocument();
    expect(within(modale).getByLabelText(/J'accepte que ce billet/)).toHaveAccessibleDescription(
      "Cochez la case pour accepter l'envoi du billet au soutien de l'éditeur.");
    expect(within(modale).getByLabelText(/J'atteste/)).toHaveAccessibleDescription(
      "Attestez que la capture ne montre aucun renseignement de santé, ou retirez-la.");
    expect(soutien.dernierSignalement).toBeNull();
    expect(await violations(container)).toEqual([]);
  });

  it("retire la capture : l'aperçu et l'attestation disparaissent, le billet part sans capture", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    const { utilisateur, modale } = await ouvrir("/aide", { soutien });
    await utilisateur.click(within(modale).getByLabelText("Joindre cette capture au billet"));
    await utilisateur.type(within(modale).getByLabelText("Titre"), "Question");
    await utilisateur.click(within(modale).getByRole("radio", { name: "P4 — Information" }));
    await utilisateur.type(within(modale).getByLabelText("Description du problème"), "Comment exporter ?");
    await utilisateur.click(within(modale).getByLabelText(/J'accepte que ce billet/));

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Envoyer le billet" }));

    // Assert
    expect(await screen.findByRole("status")).toBeInTheDocument();
    expect(soutien.dernierSignalement).toMatchObject({ capture: null, attestationCapture: false });
    expect(screen.queryByRole("img")).not.toBeInTheDocument();
  });

  it("ouvre la modale sans capture si le navigateur ne peut pas la prendre", async () => {
    // Act
    const { modale } = await ouvrir("/aide", { captureEcran: new CaptureEcranFactice(null) });

    // Assert
    expect(within(modale).getByText(/La capture de l'écran n'a pas pu être prise/)).toBeInTheDocument();
    expect(within(modale).queryByLabelText(/J'atteste/)).not.toBeInTheDocument();
  });

  it("affiche l'erreur du serveur sous le champ visé, puis ferme la modale", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.refusSignalement = new ErreurApi(400, "commun.validation.invalide", [{ champ: "capture", code: "soutien.capture-invalide" }]);
    const { utilisateur, modale } = await ouvrir("/aide", { soutien });
    await utilisateur.type(within(modale).getByLabelText("Titre"), "Titre");
    await utilisateur.click(within(modale).getByRole("radio", { name: "P2 — Moyenne" }));
    await utilisateur.type(within(modale).getByLabelText("Description du problème"), "Texte");
    await utilisateur.click(within(modale).getByLabelText(/J'accepte que ce billet/));
    await utilisateur.click(within(modale).getByLabelText(/J'atteste/));
    await utilisateur.click(within(modale).getByRole("button", { name: "Envoyer le billet" }));
    expect(await within(modale).findByText("La capture doit être une image PNG ou JPEG.")).toBeInTheDocument();

    // Act
    await utilisateur.click(within(modale).getByRole("button", { name: "Fermer" }));

    // Assert
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("ferme la confirmation en suivant le lien vers le billet", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    const { utilisateur, modale, routeur } = await ouvrir("/aide", { soutien, captureEcran: new CaptureEcranFactice(null) });
    await utilisateur.type(within(modale).getByLabelText("Titre"), "Titre");
    await utilisateur.click(within(modale).getByRole("radio", { name: "P3 — Basse" }));
    await utilisateur.type(within(modale).getByLabelText("Description du problème"), "Texte");
    await utilisateur.click(within(modale).getByLabelText(/J'accepte que ce billet/));
    await utilisateur.click(within(modale).getByRole("button", { name: "Envoyer le billet" }));

    // Act
    await utilisateur.click(await screen.findByRole("link", { name: "Voir le billet" }));

    // Assert
    expect(routeur.state.location.pathname).toBe("/soutien/billets/b-1");
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("n'est pas offert à l'opérateur de la plateforme", async () => {
    // Act
    rendreRoute("/plateforme/billets", { session: sessionPlateforme() });

    // Assert
    expect(await screen.findByRole("heading", { level: 1, name: "Billets de soutien" }, { timeout: 5000 })).toBeInTheDocument();
    expect(screen.queryByRole("button", { name: BOUTON })).not.toBeInTheDocument();
  });
});
