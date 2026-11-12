import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { RetentionGatewayHttp } from "./RetentionGatewayHttp";

describe("RetentionGatewayHttp", () => {
  it("lit et enregistre les durées, puis lit une page du registre des purges", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/retention/politique": (corps) => (corps === undefined
        ? { durees: { NOTIFICATIONS: 90 }, categories: [{ nom: "NOTIFICATIONS", minimum: 30, maximum: 3650 }] } : undefined),
      "/api/v1/retention/purges?page=2&taille=20": () => ({ elements: [], page: 2, totalPages: 2, total: 21 }),
    });
    const retention = new RetentionGatewayHttp(http);

    // Act
    const [durees, , purges] = await Promise.all([retention.lireDurees(), retention.definirDurees({ TRACES_MESSAGES: 30 }),
      retention.listerPurges(2)]);

    // Assert
    expect(durees.durees).toEqual({ NOTIFICATIONS: 90 });
    expect(purges.total).toBe(21);
    expect(http.appels.find((appel) => appel.corps !== undefined)?.corps).toEqual({ durees: { TRACES_MESSAGES: 30 } });
  });
});
