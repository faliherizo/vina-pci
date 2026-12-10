import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { SoutienGatewayHttp } from "./SoutienGatewayHttp";

const RACINE = "/api/v1/soutien/billets";

describe("SoutienGatewayHttp (ST-68, contrat de la fiche)", () => {
  it("signale un billet : capture en base64 et type séparés, consentements transmis", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [RACINE]: () => ({ id: "b-1" }) });
    const soutien = new SoutienGatewayHttp(http);

    // Act
    const id = await soutien.signaler({ titre: "T", description: "D", priorite: "P1", ecran: "/patients",
      capture: { base64: "iVBO", type: "image/png" }, consentementEnvoi: true, attestationCapture: true });

    // Assert
    expect(id).toBe("b-1");
    expect(http.appels[0]?.corps).toEqual({ titre: "T", description: "D", priorite: "P1", ecran: "/patients", capture: "iVBO",
      typeCapture: "image/png", consentementEnvoi: true, attestationCapture: true });
  });

  it("signale un billet sans capture : capture et type à null", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [RACINE]: () => ({ id: "b-2" }) });
    const soutien = new SoutienGatewayHttp(http);

    // Act
    await soutien.signaler({ titre: "T", description: "D", priorite: "P4", ecran: "/", capture: null, consentementEnvoi: true,
      attestationCapture: false });

    // Assert
    expect(http.appels[0]?.corps).toMatchObject({ capture: null, typeCapture: null, attestationCapture: false });
  });

  it("lit ses billets paginés et un billet, répond et lit la capture", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${RACINE}?page=2&taille=20`]: () => ({ elements: [], page: 2, taille: 20, total: 0, totalPages: 0 }),
      [`${RACINE}/b%2F1`]: () => ({ id: "b/1" }),
      [`${RACINE}/b%2F1/messages`]: () => undefined,
      [`${RACINE}/b%2F1/capture`]: () => "png",
    });
    const soutien = new SoutienGatewayHttp(http);

    // Act
    const [page, billet, , capture] = await Promise.all([soutien.mesBillets(2), soutien.monBillet("b/1"),
      soutien.repondreAuSoutien("b/1", "Merci"), soutien.maCapture("b/1")]);

    // Assert
    expect(page.page).toBe(2);
    expect(billet.id).toBe("b/1");
    expect(http.appels.find((appel) => appel.chemin.endsWith("/messages"))?.corps).toEqual({ texte: "Merci" });
    expect(capture).toMatch(/^data:/);
  });
});
