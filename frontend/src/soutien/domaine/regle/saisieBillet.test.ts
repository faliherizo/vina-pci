import { describe, expect, it } from "vitest";
import type { NouveauBillet } from "../modele/Billet";
import { CAPTURE_MAX_OCTETS, octetsDuBase64, validerMessage, validerSaisie } from "./saisieBillet";

const VALIDE: NouveauBillet = { titre: "Recherche bloquée", description: "La recherche ne répond plus.", priorite: "P2", ecran: "/patients",
  capture: { base64: "iVBORw0KGgo=", type: "image/png" }, consentementEnvoi: true, attestationCapture: true };

/** Base64 décodé en `octets` octets exactement (multiple de 3 : aucun remplissage). */
const base64De = (octets: number) => "A".repeat((octets / 3) * 4);

describe("saisie d'un billet (ST-68, CA-1)", () => {
  it("accepte une saisie complète, capture attestée", () => {
    // Act
    const refus = validerSaisie(VALIDE);

    // Assert
    expect(refus).toBeNull();
  });

  it("accepte un billet sans capture et sans attestation", () => {
    // Act
    const refus = validerSaisie({ ...VALIDE, capture: null, attestationCapture: false });

    // Assert
    expect(refus).toBeNull();
  });

  it("rapporte toutes les erreurs en une fois, comme le serveur (400)", () => {
    // Arrange
    const saisie: NouveauBillet = { titre: " ", description: "", priorite: null, ecran: `/${"a".repeat(300)}`,
      capture: { base64: base64De(CAPTURE_MAX_OCTETS + 3), type: "image/png" }, consentementEnvoi: false, attestationCapture: false };

    // Act
    const refus = validerSaisie(saisie);

    // Assert
    expect(refus?.statut).toBe(400);
    expect(refus?.erreurs.map((erreur) => `${erreur.champ}:${erreur.code}`)).toEqual(["titre:soutien.titre-requis",
      "priorite:soutien.priorite-invalide", "description:soutien.description-requise", "ecran:soutien.ecran-invalide",
      "capture:soutien.capture-trop-grande", "consentementEnvoi:soutien.consentement-requis",
      "attestationCapture:soutien.attestation-capture-requise"]);
  });

  it("borne le titre à 120 caractères et la description à 4 000", () => {
    // Act
    const refus = validerSaisie({ ...VALIDE, titre: "t".repeat(121), description: "d".repeat(4001) });

    // Assert
    expect(refus?.erreurs.map((erreur) => erreur.code)).toEqual(["soutien.titre-trop-long", "soutien.description-trop-longue"]);
  });

  it("admet une capture de 3 Mio exactement", () => {
    // Act
    const refus = validerSaisie({ ...VALIDE, capture: { base64: base64De(CAPTURE_MAX_OCTETS - 1) + "AA==", type: "image/jpeg" } });

    // Assert
    expect(refus).toBeNull();
  });

  it.each([["AAAA", 3], ["AAA=", 2], ["AA==", 1]])("décode « %s » en %i octets", (base64, octets) => {
    // Act
    const taille = octetsDuBase64(base64);

    // Assert
    expect(taille).toBe(octets);
  });

  it.each([["Merci", null], ["  ", "soutien.texte-requis"], ["m".repeat(4001), "soutien.texte-trop-long"]])(
    "valide la réponse « %s »", (texte, code) => {
      // Act
      const refus = validerMessage(texte);

      // Assert
      expect(refus?.erreurDuChamp("texte") ?? null).toBe(code);
    });
});
