import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { TransmissionGatewayHttp } from "./TransmissionGatewayHttp";

const etat = { id: "e1", code: "CONFIRME", libelles: { "fr-CA": "Confirmé" }, estEnVigueur: true };

describe("TransmissionGatewayHttp", () => {
  it("lit les valeurs désignables, la désignation et une page de la file, puis enregistre la désignation", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/surveillance/parametres": () => ({ catalogues: [], valeurs: { etats: [etat], programmes: [], organismes: [etat] } }),
      "/api/v1/transmissions/designation": (corps) => (corps === undefined ? { etatDeclencheur: "e1", programmes: [] } : undefined),
      "/api/v1/transmissions?page=2&taille=20": () => ({ elements: [], page: 2, totalPages: 2, total: 21 }),
    });
    const transmission = new TransmissionGatewayHttp(http);

    // Act
    const [referentiel, designation, , file] = await Promise.all([transmission.lireReferentiel(), transmission.lireDesignation(),
      transmission.definirDesignation({ etatDeclencheur: null, programmes: ["p1"], portagesVersAdmission: true, declarationsManuelles: true }), transmission.listerTransmissions(2)]);

    // Assert
    expect(referentiel).toEqual({ etats: [etat], programmes: [] });
    expect(designation.etatDeclencheur).toBe("e1");
    expect(file.total).toBe(21);
    expect(http.appels.find((appel) => appel.corps !== undefined)?.corps).toEqual({ etatDeclencheur: null, programmes: ["p1"], portagesVersAdmission: true, declarationsManuelles: true });
  });

  it("filtre la file sur les déclarations SI-SPIN à saisir et marque une déclaration saisie", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/transmissions?page=1&taille=20&statut=A_SAISIR&destination=SI_SPIN": () => ({ elements: [], page: 1, totalPages: 0, total: 0 }),
      "/api/v1/transmissions/t%2F1/saisie": () => undefined,
    });
    const transmission = new TransmissionGatewayHttp(http);

    // Act
    const [file] = await Promise.all([transmission.listerTransmissions(1, { statut: "A_SAISIR", destination: "SI_SPIN" }), transmission.saisir("t/1")]);

    // Assert
    expect(file.total).toBe(0);
    expect(http.appels.map((appel) => appel.chemin)).toContain("/api/v1/transmissions/t%2F1/saisie");
  });
});
