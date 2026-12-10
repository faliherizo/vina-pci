import { describe, expect, it } from "vitest";
import { billetExemple, SoutienMemoire } from "./SoutienMemoire";

/** Refus de la doublure que l'interface ne permet pas d'atteindre (actions masquées) : même contrat que l'API. */
describe("SoutienMemoire", () => {
  it("refuse une réponse à un billet fermé (409 soutien.billet-ferme)", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ statut: "FERME" })];

    // Act & Assert
    await expect(soutien.repondreAuSoutien("b-1", "Encore là ?")).rejects.toMatchObject({ statut: 409, code: "soutien.billet-ferme" });
  });

  it("refuse la lecture d'une capture absente (404)", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ aCapture: false })];

    // Act & Assert
    await expect(soutien.maCapture("b-1")).rejects.toMatchObject({ statut: 404, code: "soutien.capture-absente" });
  });

  it("garde le statut d'un billet nouveau quand le demandeur répond", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple()];

    // Act
    await soutien.repondreAuSoutien("b-1", "Précision");

    // Assert
    expect(soutien.billets[0]?.statut).toBe("NOUVEAU");
  });

  it("ramène à « pris en charge » un billet résolu auquel le demandeur répond", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ statut: "RESOLU" })];

    // Act
    await soutien.repondreAuSoutien("b-1", "Le problème revient.");

    // Assert
    expect(soutien.billets[0]?.statut).toBe("PRIS_EN_CHARGE");
  });

  it("refuse de repasser un billet au statut qu'il a déjà (409 soutien.transition-invalide)", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ statut: "RESOLU" })];

    // Act & Assert
    await expect(soutien.changerStatut("b-1", "RESOLU")).rejects.toMatchObject({ statut: 409, code: "soutien.transition-invalide" });
  });

  it("filtre la file par statut, billets fermés compris", async () => {
    // Arrange
    const soutien = new SoutienMemoire();
    soutien.billets = [billetExemple({ id: "b-1", statut: "FERME" }), billetExemple({ id: "b-2" })];

    // Act
    const page = await soutien.file({ priorite: null, statut: "FERME", ouverts: false }, 1);

    // Assert
    expect(page.elements.map((billet) => billet.id)).toEqual(["b-1"]);
  });

  it("range en P4 un signalement reçu sans priorité", async () => {
    // Arrange
    const soutien = new SoutienMemoire();

    // Act
    await soutien.signaler({ titre: "T", description: "D", priorite: null, ecran: "/", capture: null, consentementEnvoi: true,
      attestationCapture: false });

    // Assert
    expect(soutien.billets[0]?.priorite).toBe("P4");
  });

  it("refuse un reclassement d'un billet introuvable", async () => {
    // Arrange
    const soutien = new SoutienMemoire();

    // Act & Assert
    await expect(soutien.reclasser("b-9", "P1")).rejects.toMatchObject({ statut: 404 });
  });
});
