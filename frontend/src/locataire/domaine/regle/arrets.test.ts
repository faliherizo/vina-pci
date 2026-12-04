import { describe, expect, it } from "vitest";
import type { AvisArret } from "../modele/ArretPlanifie";
import { instantSaisi, messageDansLaLangue, statutAvisArret } from "./arrets";

const AVIS: AvisArret = { id: "a-1", debut: "2026-12-06T02:00:00.000Z", fin: "2026-12-06T04:00:00.000Z", messageFr: "Mise à jour",
  messageEn: "Update", tousLesLocataires: true, locataires: [], publieLe: "2026-12-04T12:00:00.000Z", retireLe: null };

describe("statutAvisArret (ST-41)", () => {
  it.each([
    ["2026-12-05T00:00:00.000Z", "A_VENIR"],
    ["2026-12-06T02:00:00.000Z", "EN_COURS"],
    ["2026-12-06T04:00:00.000Z", "TERMINE"],
  ])("à %s, l'avis est %s", (instant, attendu) => {
    // Arrange
    const maintenant = new Date(instant);

    // Act
    const statut = statutAvisArret(AVIS, maintenant);

    // Assert
    expect(statut).toBe(attendu);
  });

  it("dit retiré un avis retiré, quelle que soit l'heure", () => {
    // Arrange
    const retire = { ...AVIS, retireLe: "2026-12-04T13:00:00.000Z" };

    // Act
    const statut = statutAvisArret(retire, new Date("2026-12-06T03:00:00.000Z"));

    // Assert
    expect(statut).toBe("RETIRE");
  });
});

describe("messageDansLaLangue (ST-41)", () => {
  it.each([["fr-CA", "Mise à jour"], ["en-CA", "Update"]])("en %s, affiche « %s »", (langue, attendu) => {
    // Arrange
    const arret = { messageFr: "Mise à jour", messageEn: "Update" };

    // Act
    const message = messageDansLaLangue(arret, langue);

    // Assert
    expect(message).toBe(attendu);
  });
});

describe("instantSaisi (ST-41)", () => {
  it.each([[""], ["   "], ["pas une date"]])("rend null pour la saisie « %s »", (saisie) => {
    // Arrange
    const valeur = saisie;

    // Act
    const instant = instantSaisi(valeur);

    // Assert
    expect(instant).toBeNull();
  });

  it("convertit l'heure locale saisie en instant ISO", () => {
    // Arrange
    const saisie = "2026-12-06T02:00";

    // Act
    const instant = instantSaisi(saisie);

    // Assert
    expect(instant).toBe(new Date(2026, 11, 6, 2, 0).toISOString());
  });
});
