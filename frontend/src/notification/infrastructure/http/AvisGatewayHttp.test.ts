import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { AvisGatewayHttp } from "./AvisGatewayHttp";

const AVIS = { id: "a/1", type: "ALERTE_PORTEUR", chemin: "/alertes", emisLe: "2026-12-04T10:00:00Z", lu: false };

describe("AvisGatewayHttp", () => {
  it("lit une page d'avis et le compteur de non lus", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/notifications/avis?page=2&taille=20": () => ({ elements: [AVIS], page: 2, totalPages: 2, total: 21 }),
      "/api/v1/notifications/avis/non-lus": () => ({ nombre: 3 }),
    });
    const gateway = new AvisGatewayHttp(http);

    // Act
    const [page, nombre] = await Promise.all([gateway.lister(2), gateway.nonLus()]);

    // Assert
    expect(page.elements).toEqual([AVIS]);
    expect(nombre).toBe(3);
  });

  it("encode l'avis lu dans le chemin et sait tout marquer comme lu", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/notifications/avis/a%2F1/lecture": () => undefined,
      "/api/v1/notifications/avis/lecture": () => undefined,
    });
    const gateway = new AvisGatewayHttp(http);

    // Act
    await Promise.all([gateway.lire("a/1"), gateway.toutLire()]);

    // Assert
    expect(http.appels.map((appel) => appel.chemin)).toEqual(["/api/v1/notifications/avis/a%2F1/lecture",
      "/api/v1/notifications/avis/lecture"]);
  });
});
