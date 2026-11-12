import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ConfigurationGatewayHttp } from "./ConfigurationGatewayHttp";

describe("ConfigurationGatewayHttp", () => {
  it("lit la session et le tableau de bord, puis enregistre la composition", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/configuration/session": () => ({ sujet: "moi", permissions: ["surveillance.lire"], indicateurs: ["CAS_SUIVIS"] }),
      "/api/v1/configuration/tableau-de-bord": (corps) => (corps === undefined
        ? { indicateurs: ["SIGNAUX"], disponibles: ["SIGNAUX"], estParDefaut: false } : undefined),
    });
    const configuration = new ConfigurationGatewayHttp(http);

    // Act
    const [session, tableau] = await Promise.all([configuration.lireSession(), configuration.lireTableauDeBord(),
      configuration.definirTableauDeBord(["SIGNAUX", "CAS_SUIVIS"])]);

    // Assert
    expect(session.indicateurs).toEqual(["CAS_SUIVIS"]);
    expect(tableau.estParDefaut).toBe(false);
    expect(http.appels.at(-1)?.corps).toEqual({ indicateurs: ["SIGNAUX", "CAS_SUIVIS"] });
  });

  it("crée, rédige et publie un formulaire en n'envoyant que les contraintes saisies", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/configuration/formulaires": (corps) => (corps === undefined ? [] : { id: "f-1" }),
      "/api/v1/configuration/formulaires/f%2F1/brouillon": () => undefined,
      "/api/v1/configuration/formulaires/f%2F1/publication": () => undefined,
      "/api/v1/referentiels/catalogues": () => [{ id: "k", code: "sites", libelles: {} }],
    });
    const configuration = new ConfigurationGatewayHttp(http);
    const champ = { code: "delai", libelle: "Délai", type: "NOMBRE", estObligatoire: false, longueurMaximale: "", minimum: "0", maximum: "neuf",
      catalogueId: "" };

    // Act
    const [formulaires, id, , , , catalogues] = await Promise.all([configuration.listerFormulaires(),
      configuration.creerFormulaire({ code: "", libelleFr: "", champs: [champ] }), configuration.creerFormulaire({ code: "iso", libelleFr: "ISO", champs: [] }), configuration.redigerFormulaire("f/1", [{ ...champ, catalogueId: "k" }]),
      configuration.publierFormulaire("f/1"), configuration.listerCatalogues()]);

    // Assert
    expect(formulaires).toEqual([]);
    expect(id).toBe("f-1");
    expect(catalogues).toEqual([{ id: "k", code: "sites" }]);
    expect(http.appels[1]?.corps).toEqual({ libelles: {}, champs: [{ code: "delai", libelles: { "fr-CA": "Délai" }, type: "NOMBRE",
      estObligatoire: false, minimum: 0, maximum: "neuf" }] });
    expect(http.appels[2]?.corps).toEqual({ code: "iso", libelles: { "fr-CA": "ISO" }, champs: [] });
    expect(http.appels[3]?.corps).toEqual({ champs: [{ code: "delai", libelles: { "fr-CA": "Délai" }, type: "NOMBRE", estObligatoire: false,
      minimum: 0, maximum: "neuf", catalogueId: "k" }] });
  });
});
