import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ArretsPlanifiesGatewayHttp } from "./ArretsPlanifiesGatewayHttp";

describe("ArretsPlanifiesGatewayHttp (ST-41)", () => {
  it("lit les arrêts annoncés au tenant de la session", async () => {
    // Arrange
    const arret = { id: "a-1", debut: "2099-12-10T07:00:00.000Z", fin: "2099-12-10T09:00:00.000Z", messageFr: "Arrêt", messageEn: "Outage" };
    const http = new ClientHttpFactice({ "/api/v1/arrets-planifies": () => [arret] });
    const arrets = new ArretsPlanifiesGatewayHttp(http);

    // Act
    const lus = await arrets.enVigueur();

    // Assert
    expect(lus).toEqual([arret]);
  });
});
