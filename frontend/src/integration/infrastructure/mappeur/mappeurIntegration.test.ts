import { describe, expect, it } from "vitest";
import { versConnecteur, versDemandeConnecteur, versMessage } from "./mappeurIntegration";

describe("mappeurIntegration", () => {
  it("garde le type provincial transmis", () => {
    // Act
    const connecteur = versConnecteur({ id: "c", code: "C", nom: "N", systemeSource: "S", installationId: "i",
      typeDossier: "DOSSIER", typeProvincial: "NAM", actif: false });

    // Assert
    expect(connecteur).toMatchObject({ typeProvincial: "NAM", estActif: false });
  });

  it("donne un motif explicite à un message qui n'en porte pas", () => {
    // Act
    const message = versMessage({ id: "m", connecteurId: "c", controle: "M1", evenement: "A01", motif: null, recuLe: "t" });

    // Assert
    expect(message.motif).toBe("integration.motif-inconnu");
  });

  it("garde le motif transmis", () => {
    // Act
    const message = versMessage({ id: "m", connecteurId: "c", controle: "M1", evenement: "A01",
      motif: "patient.identite.ambigue", recuLe: "t" });

    // Assert
    expect(message.motif).toBe("patient.identite.ambigue");
  });

  it("ne transmet le flux consolidé que s'il est choisi (ST-30)", () => {
    // Arrange
    const nouveau = { code: "E", nom: "N", systemeSource: "S", installationId: "i", typeDossier: "D", typeProvincial: "",
      estInstallationParMessage: true };

    // Act
    const demande = versDemandeConnecteur(nouveau);

    // Assert
    expect(demande).toEqual({ code: "E", nom: "N", systemeSource: "S", installationId: "i", typeDossier: "D", installationParMessage: true });
    expect(versConnecteur({ id: "c", code: "E", nom: "N", systemeSource: "S", installationId: "i", typeDossier: "D",
      installationParMessage: true, actif: true }).estInstallationParMessage).toBe(true);
  });
});
