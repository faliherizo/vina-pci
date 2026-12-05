import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ExtractionGatewayHttp } from "./ExtractionGatewayHttp";

const CLE = { id: "c/1", libelle: "Classeur", etat: "ACTIVE", emiseLe: "2026-12-01T14:00:00Z", expireLe: "2026-12-31T14:00:00Z",
  revoqueeLe: null, derniereUtilisation: null };

describe("ExtractionGatewayHttp (ST-45)", () => {
  it("lit une page de clés et encode la clé révoquée dans le chemin", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/extraction/cles?page=2&taille=20": () => ({ elements: [CLE], page: 2, totalPages: 2, total: 21 }),
      "/api/v1/extraction/cles/c%2F1/revocation": () => undefined,
    });
    const gateway = new ExtractionGatewayHttp(http);

    // Act
    const [page] = await Promise.all([gateway.lister(2), gateway.revoquer("c/1")]);

    // Assert
    expect(page.elements).toEqual([CLE]);
    expect(http.appels.map((appel) => appel.chemin)).toContain("/api/v1/extraction/cles/c%2F1/revocation");
  });

  it("n'envoie la durée que si elle est saisie", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/extraction/cles": () => ({ id: "c-1", cle: "pci_ext_x", expireLe: "2026-12-31T14:00:00Z" }) });
    const gateway = new ExtractionGatewayHttp(http);

    // Act
    await Promise.all([gateway.emettre({ libelle: "Classeur", joursValidite: " " }), gateway.emettre({ libelle: "Tableau", joursValidite: "7" })]);

    // Assert
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ libelle: "Classeur" }, { libelle: "Tableau", joursValidite: 7 }]);
  });
});
