import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { OrganisationGatewayHttp } from "./OrganisationGatewayHttp";

const UNITE = { id: "u", installationId: "i/1", code: "4E", nom: "Médecine" };

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/installations": (corps?: unknown) => (corps === undefined
      ? [{ id: "i", code: "HGAT", nom: "Hôpital", activeDu: "2020-01-01", estActive: true }]
      : { id: "nouvelle" }),
    "/api/v1/installations/parametres": (corps?: unknown) => (corps === undefined
      ? { catalogues: [{ id: "k", code: "natures", libelles: { "fr-CA": "Natures" } }] } : undefined),
    "/api/v1/installations/types": () => [{ id: "t", code: "CH", libelles: { "fr-CA": "Centre hospitalier" }, estEnVigueur: true }],
    "/api/v1/installations/i%2F1/fermeture": () => undefined,
    "/api/v1/installations/i%2F1/unites": (corps?: unknown) => (corps === undefined ? [UNITE, { ...UNITE, id: "u-p", clienteleId: "c" }]
      : { id: "u-2" }),
    "/api/v1/installations/clienteles": () => [{ id: "c", code: "PED", libelles: { "fr-CA": "Pédiatrie" }, estEnVigueur: true }],
    "/api/v1/installations/parametres/clienteles": () => undefined,
    "PUT /api/v1/installations/i%2F1/unites/u%2F2/clientele": () => undefined,
  });
  return { http, organisation: new OrganisationGatewayHttp(http) };
}

describe("OrganisationGatewayHttp", () => {
  it("lit les installations du tenant", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const installations = await organisation.listerInstallations();

    // Assert
    expect(installations).toEqual([{ id: "i", code: "HGAT", nom: "Hôpital", activeDu: "2020-01-01", activeAu: null, estActive: true,
      typeId: null }]);
  });

  it("crée une installation et renvoie son identifiant", async () => {
    // Arrange
    const { http, organisation } = gateway();

    // Act
    const id = await organisation.creerInstallation({ code: "HGAT", nom: "Hôpital", activeDu: "", typeId: "" });

    // Assert
    expect(id).toBe("nouvelle");
    expect(http.appels).toEqual([{ chemin: "/api/v1/installations", corps: { code: "HGAT", nom: "Hôpital" } }]);
  });

  it("lit les types d'installation du catalogue du tenant", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const types = await organisation.listerTypes();

    // Assert
    expect(types).toEqual([{ id: "t", code: "CH", libelles: { "fr-CA": "Centre hospitalier" }, estEnVigueur: true }]);
  });

  it("lit les paramètres sans catalogue désigné", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const parametres = await organisation.lireParametres();

    // Assert
    expect(parametres).toEqual({ catalogueTypesInstallationId: null, catalogueClientelesId: null,
      catalogues: [{ id: "k", code: "natures", libelles: { "fr-CA": "Natures" } }] });
  });

  it("désigne un catalogue puis retire la désignation", async () => {
    // Arrange
    const { http, organisation } = gateway();
    await organisation.designerCatalogueTypes("k");

    // Act
    await organisation.designerCatalogueTypes("");

    // Assert
    expect(http.appels).toEqual([
      { chemin: "/api/v1/installations/parametres", corps: { catalogueTypesInstallationId: "k" } },
      { chemin: "/api/v1/installations/parametres", corps: { catalogueTypesInstallationId: null } },
    ]);
  });

  it("ferme une installation en encodant son identifiant dans le chemin", async () => {
    // Arrange
    const { http, organisation } = gateway();

    // Act
    await organisation.fermerInstallation("i/1", "2027-01-01");

    // Assert
    expect(http.appels).toEqual([{ chemin: "/api/v1/installations/i%2F1/fermeture", corps: { date: "2027-01-01" } }]);
  });

  it("lit les unités d'une installation", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const unites = await organisation.listerUnites("i/1");

    // Assert
    expect(unites).toEqual([{ ...UNITE, clienteleId: null }, { ...UNITE, id: "u-p", clienteleId: "c" }]);
  });

  it("ajoute une unité et renvoie son identifiant", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const id = await organisation.creerUnite("i/1", { code: "4E", nom: "Médecine" });

    // Assert
    expect(id).toBe("u-2");
  });

  it("lit les clientèles du catalogue désigné (ST-36 b)", async () => {
    // Arrange
    const { organisation } = gateway();

    // Act
    const clienteles = await organisation.listerClienteles();

    // Assert
    expect(clienteles).toEqual([{ id: "c", code: "PED", libelles: { "fr-CA": "Pédiatrie" }, estEnVigueur: true }]);
  });

  it("désigne le catalogue des clientèles puis retire la désignation", async () => {
    // Arrange
    const { http, organisation } = gateway();

    // Act
    await Promise.all([organisation.designerCatalogueClienteles("k"), organisation.designerCatalogueClienteles("")]);

    // Assert
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ catalogueClientelesId: "k" }, { catalogueClientelesId: null }]);
  });

  it("attribue puis retire la clientèle d'une unité par un remplacement, identifiants encodés", async () => {
    // Arrange
    const { http, organisation } = gateway();

    // Act
    await Promise.all([organisation.attribuerClientele("i/1", "u/2", "c"), organisation.attribuerClientele("i/1", "u/2", "")]);

    // Assert
    expect(http.appels).toEqual([{ chemin: "PUT /api/v1/installations/i%2F1/unites/u%2F2/clientele", corps: { clienteleId: "c" } },
      { chemin: "PUT /api/v1/installations/i%2F1/unites/u%2F2/clientele", corps: { clienteleId: null } }]);
  });
});
