import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ConnexionGatewayHttp } from "./ConnexionGatewayHttp";

const PROFIL = { code: "administratrice-demo", libelles: { "fr-CA": "Administratrice" }, portee: "locataire" };

describe("ConnexionGatewayHttp", () => {
  it("lit les profils et ouvre la session du profil choisi", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/developpement/profils": () => [PROFIL],
      "/api/v1/developpement/sessions": () => ({ jeton: "jeton-frais", expireLe: "2026-11-13T20:00:00Z" }),
    });
    const connexion = new ConnexionGatewayHttp(http);

    // Act
    const [profils, jeton] = await Promise.all([connexion.profils(), connexion.ouvrir("administratrice-demo")]);

    // Assert
    expect(profils).toEqual([PROFIL]);
    expect(jeton).toBe("jeton-frais");
    expect(http.appels.find((appel) => appel.corps !== undefined)?.corps).toEqual({ profil: "administratrice-demo" });
  });
});
