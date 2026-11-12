import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { IntegrationGatewayHttp } from "./IntegrationGatewayHttp";

const INTEGRATION = "/api/v1/integration";
const CONNECTEUR = { id: "c", code: "C", nom: "N", systemeSource: "S", installationId: "i", typeDossier: "DOSSIER", actif: true };

function gateway() {
  const http = new ClientHttpFactice({
    [`${INTEGRATION}/connecteurs`]: (corps?: unknown) => (corps === undefined ? [CONNECTEUR] : { id: "c-2" }),
    [`${INTEGRATION}/connecteurs/c%2F1/desactivation`]: () => undefined,
    [`${INTEGRATION}/connecteurs/c%2F1/reactivation`]: () => undefined,
    [`${INTEGRATION}/exceptions?page=2&taille=10`]: () => ({ elements: [{ id: "m", connecteurId: "c", controle: "M1",
      evenement: "A01", motif: "integration.unite-inconnue", recuLe: "2026-11-02T13:30:00Z" }], page: 2, taille: 10, total: 21,
    totalPages: 2 }),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull" }],
    "/api/v1/referentiels/types-identifiant": () => [{ code: "DOSSIER", estActif: true }, { code: "NAS", estActif: false }],
  });
  return { http, integration: new IntegrationGatewayHttp(http) };
}

describe("IntegrationGatewayHttp", () => {
  it("lit les connecteurs, les installations et les seuls types actifs", async () => {
    // Arrange
    const { integration } = gateway();

    // Act
    const [connecteurs, installations, types] = await Promise.all([integration.listerConnecteurs(),
      integration.listerInstallations(), integration.listerTypesIdentifiant()]);

    // Assert
    expect(connecteurs).toEqual([{ id: "c", code: "C", nom: "N", systemeSource: "S", installationId: "i", typeDossier: "DOSSIER",
      typeProvincial: null, estActif: true }]);
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
    expect(types).toEqual(["DOSSIER"]);
  });

  it("crée un connecteur sans transmettre les champs vides", async () => {
    // Arrange
    const { http, integration } = gateway();

    // Act
    const id = await integration.creerConnecteur({ code: " C ", nom: "N", systemeSource: "S", installationId: "i",
      typeDossier: "DOSSIER", typeProvincial: "" });

    // Assert
    expect(id).toBe("c-2");
    expect(http.appels.at(-1)?.corps).toEqual({ code: "C", nom: "N", systemeSource: "S", installationId: "i",
      typeDossier: "DOSSIER" });
  });

  it("désactive puis réactive un connecteur en échappant son identifiant", async () => {
    // Arrange
    const { http, integration } = gateway();

    // Act
    await Promise.all([integration.changerEtat("c/1", false), integration.changerEtat("c/1", true)]);

    // Assert
    expect(http.appels.map((appel) => appel.chemin)).toEqual([`${INTEGRATION}/connecteurs/c%2F1/desactivation`,
      `${INTEGRATION}/connecteurs/c%2F1/reactivation`]);
  });

  it("lit une page de messages en exception", async () => {
    // Arrange
    const { integration } = gateway();

    // Act
    const page = await integration.listerExceptions(2);

    // Assert
    expect(page).toEqual({ elements: [{ id: "m", connecteurId: "c", controle: "M1", evenement: "A01",
      motif: "integration.unite-inconnue", recuLe: "2026-11-02T13:30:00Z" }], page: 2, totalPages: 2, total: 21 });
  });
});
