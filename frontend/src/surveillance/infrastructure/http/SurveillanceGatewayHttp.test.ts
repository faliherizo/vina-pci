import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { SurveillanceGatewayHttp } from "./SurveillanceGatewayHttp";

const RACINE = "/api/v1/surveillance";
const DEFINITION = { id: "d/1", code: "sarm", libelles: { "fr-CA": "SARM" }, programmeId: "p", versions: [
  { numero: 1, criteres: [{ type: "ORGANISME", valeurs: ["o"] }, { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }],
    auteur: "a", effetDu: "2026-01-01", approbateur: "b" },
  { numero: 2, criteres: [{ type: "SPECIMEN", valeurs: ["s"], heures: null }], auteur: "a" }] };

function gateway() {
  const http = new ClientHttpFactice({
    [`${RACINE}/definitions`]: (corps?: unknown) => (corps === undefined ? [DEFINITION] : { id: "d-2" }),
    [`${RACINE}/definitions/d%2F1/versions`]: () => ({ numero: 2 }),
    [`${RACINE}/definitions/d%2F1/publication`]: () => ({ numero: 2, effetDu: "2026-03-01" }),
    [`${RACINE}/definitions/d%2F1/versions/2/simulation?jours=30`]: () => ({ resultatsEvalues: 10, candidats: 2, estTronquee: false }),
    [`${RACINE}/parametres`]: (corps?: unknown) => (corps === undefined ? { catalogues: [], programmes: [], organismes: [],
      specimens: [] } : undefined),
  });
  return { http, surveillance: new SurveillanceGatewayHttp(http) };
}

describe("SurveillanceGatewayHttp", () => {
  it("lit les définitions en traduisant les champs absents en null", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const [definition] = await surveillance.listerDefinitions();

    // Assert
    expect(definition?.versions).toEqual([
      { numero: 1, auteur: "a", effetDu: "2026-01-01", approbateur: "b", criteres: [{ type: "ORGANISME", valeurs: ["o"], heures: null },
        { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }] },
      { numero: 2, auteur: "a", effetDu: null, approbateur: null, criteres: [{ type: "SPECIMEN", valeurs: ["s"], heures: null }] }]);
  });

  it("crée une définition avec son libellé français", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    const id = await surveillance.creerDefinition({ code: "sarm", libelle: "SARM", programmeId: "p" });

    // Assert
    expect(id).toBe("d-2");
    expect(http.appels.at(-1)?.corps).toEqual({ code: "sarm", libelles: { "fr-CA": "SARM" }, programmeId: "p" });
  });

  it("n'envoie ni libellé vide ni programme non choisi", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.creerDefinition({ code: "sarm", libelle: "", programmeId: "" });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ code: "sarm", libelles: {} });
  });

  it("rédige un brouillon sans seuil pour les critères de valeurs", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    const numero = await surveillance.rediger("d/1", [{ type: "ORGANISME", valeurs: ["o"], heures: null },
      { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }]);

    // Assert
    expect(numero).toBe(2);
    expect(http.appels.at(-1)?.corps).toEqual({ criteres: [{ type: "ORGANISME", valeurs: ["o"] },
      { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }] });
  });

  it.each([["2026-03-01", { effetDu: "2026-03-01" }], ["", {}]])("publie avec la date d'effet « %s »", async (effet, corps) => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.publier("d/1", effet);

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual(corps);
  });

  it("simule une version", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const simulation = await surveillance.simuler("d/1", 2, 30);

    // Assert
    expect(simulation).toEqual({ resultatsEvalues: 10, candidats: 2, estTronquee: false });
  });

  it("lit les paramètres sans désignation", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const parametres = await surveillance.lireParametres();

    // Assert
    expect(parametres.catalogueProgrammesId).toBeNull();
  });

  it.each([["k-p", { catalogueProgrammesId: "k-p" }], [null, {}]])("désigne le catalogue des programmes %s", async (catalogue, corps) => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.designer(catalogue);

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual(corps);
  });
});
