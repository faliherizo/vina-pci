import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { SurveillanceGatewayHttp } from "./SurveillanceGatewayHttp";

const RACINE = "/api/v1/surveillance";
const DEFINITION = { id: "d/1", code: "sarm", libelles: { "fr-CA": "SARM" }, programmeId: "p", versions: [
  { numero: 1, criteres: [{ type: "ORGANISME", valeurs: ["o"] }, { type: "DELAI_ADMISSION", valeurs: [], heures: 48 }],
    auteur: "a", effetDu: "2026-01-01", approbateur: "b" },
  { numero: 2, criteres: [{ type: "SPECIMEN", valeurs: ["s"], heures: null }], auteur: "a" }] };

const PARAMETRES = { catalogues: [], workflow: { transitions: [] }, valeurs: { programmes: [], organismes: [], specimens: [],
  etats: [], motifs: [] } };
const DETECTE = { id: "c-0", patientId: "p", programmeId: "g", debut: "2026-03-01", signaleLe: "2026-03-02T13:00:00Z",
  detection: { definitionId: "d", numeroVersion: 2, resultatId: "r" }, version: 0 };
const DECLARE = { id: "c/1", patientId: "p", programmeId: "g", installationId: "i-1", debut: "2026-03-01",
  signaleLe: "2026-03-02T13:00:00Z", detection: null, declarePar: "moi", etatId: "e1", version: 2, acquisition: "NOSOCOMIALE" };

function gateway() {
  const http = new ClientHttpFactice({
    [`${RACINE}/definitions`]: (corps?: unknown) => (corps === undefined ? [DEFINITION] : { id: "d-2" }),
    [`${RACINE}/definitions/d%2F1/versions`]: () => ({ numero: 2 }),
    [`${RACINE}/definitions/d%2F1/publication`]: () => ({ numero: 2, effetDu: "2026-03-01" }),
    [`${RACINE}/definitions/d%2F1/versions/2/simulation?jours=30`]: () => ({ resultatsEvalues: 10, candidats: 2, estTronquee: false }),
    [`${RACINE}/parametres`]: (corps?: unknown) => (corps === undefined ? PARAMETRES : undefined),
    [`${RACINE}/parametres/workflow/catalogues`]: () => undefined,
    [`${RACINE}/parametres/workflow/regles`]: () => undefined,
    [`${RACINE}/cas?page=1&taille=10`]: () => ({ elements: [DETECTE, DECLARE], page: 1, totalPages: 1 }),
    [`${RACINE}/cas?page=2&taille=10&patientId=p%2F1`]: () => ({ elements: [], page: 2, totalPages: 1 }),
    [`${RACINE}/cas?page=1&taille=10&acquisition=COMMUNAUTAIRE`]: () => ({ elements: [{ ...DECLARE, acquisition: "AUTRE" }], page: 1,
      totalPages: 1 }),
    [`${RACINE}/parametres/acquisition`]: (corps?: unknown) => (corps === undefined ? { seuilHeures: 48 } : undefined),
    [`${RACINE}/cas/c%2F1`]: () => ({ cas: DECLARE, decisions: [{ id: "x", departId: "e1", arriveeId: "e2", motifId: "m",
      auteur: "moi", decideLe: "2026-11-11T15:00:00Z" }, { id: "y", departId: "e2", arriveeId: "e1", motifId: "m", auteur: "moi",
      decideLe: "2026-11-11T16:00:00Z", numeroVersion: 3 }] }),
    [`${RACINE}/cas`]: () => ({ id: "c-9" }),
    [`${RACINE}/cas/c%2F1/correction`]: () => undefined,
    [`${RACINE}/cas/c%2F1/decisions`]: () => undefined,
    "/api/v1/installations": () => [{ id: "i-1", code: "HULL", nom: "Hull", estActive: true },
      { id: "i-2", code: "VIEUX", nom: "Fermé", estActive: false }],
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

  it("lit le workflow non configuré en null", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const parametres = await surveillance.lireParametres();

    // Assert
    expect(parametres.workflow).toEqual({ catalogueEtatsId: null, catalogueMotifsId: null, etatInitialId: null, transitions: [] });
  });

  it.each([["k-e", "k-m", { catalogueEtatsId: "k-e", catalogueMotifsId: "k-m" }], [null, null, {}]])(
    "désigne les catalogues du workflow %s et %s", async (etats, motifs, corps) => {
      // Arrange
      const { http, surveillance } = gateway();

      // Act
      await surveillance.designerCataloguesWorkflow(etats, motifs);

      // Assert
      expect(http.appels.at(-1)?.corps).toEqual(corps);
    });

  it.each([["e1", { etatInitialId: "e1", transitions: [{ departId: "e1", arriveeId: "e2" }] }],
    ["", { transitions: [{ departId: "e1", arriveeId: "e2" }] }]])("définit les règles avec l'état initial « %s »",
    async (initial, corps) => {
      // Arrange
      const { http, surveillance } = gateway();

      // Act
      await surveillance.definirRegles(initial, [{ departId: "e1", arriveeId: "e2" }]);

      // Assert
      expect(http.appels.at(-1)?.corps).toEqual(corps);
    });

  it("lit le registre en distinguant détection et déclaration", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const page = await surveillance.listerCas(1, null);

    // Assert
    expect(page.elements.map((cas) => [cas.origine, cas.installationId, cas.etatId])).toEqual([
      [{ nature: "detection", numeroVersion: 2 }, null, null], [{ nature: "declaration", auteur: "moi" }, "i-1", "e1"]]);
  });

  it("lit l'acquisition de chaque cas, indéterminée si l'API ne la donne pas", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const page = await surveillance.listerCas(1, null);

    // Assert
    expect(page.elements.map((cas) => cas.acquisition)).toEqual(["INDETERMINEE", "NOSOCOMIALE"]);
  });

  it("filtre le registre par acquisition et ramène une valeur inconnue à indéterminée", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const page = await surveillance.listerCas(1, null, "COMMUNAUTAIRE");

    // Assert
    expect(page.elements.map((cas) => cas.acquisition)).toEqual(["INDETERMINEE"]);
  });

  it("lit le seuil d'acquisition nosocomiale", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const seuil = await surveillance.lireSeuilNosocomial();

    // Assert
    expect(seuil).toBe(48);
  });

  it("lit un seuil absent en null", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}/parametres/acquisition`]: () => ({}) });

    // Act
    const seuil = await new SurveillanceGatewayHttp(http).lireSeuilNosocomial();

    // Assert
    expect(seuil).toBeNull();
  });

  it.each([["72", { seuilHeures: 72 }], ["", {}]])("définit le seuil « %s »", async (heures, corps) => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.definirSeuilNosocomial(heures);

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual(corps);
  });

  it("filtre le registre par patient", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const page = await surveillance.listerCas(2, "p/1");

    // Assert
    expect(page).toEqual({ elements: [], page: 2, totalPages: 1 });
  });

  it("lit un cas et son historique", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const detail = await surveillance.lireCas("c/1");

    // Assert
    expect(detail.decisions.map((decision) => decision.numeroVersion)).toEqual([null, 3]);
    expect(detail.cas.version).toBe(2);
  });

  it("déclare un cas sans transmettre les champs vides", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    const id = await surveillance.declarerCas("p", { programmeId: "g", installationId: "", debut: "2026-03-01" });

    // Assert
    expect(id).toBe("c-9");
    expect(http.appels.at(-1)?.corps).toEqual({ patientId: "p", programmeId: "g", debut: "2026-03-01" });
  });

  it("corrige un cas en rappelant sa version", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.corrigerCas("c/1", 2, { programmeId: "g", installationId: "i-1", debut: "2026-03-01" });

    // Assert
    expect(http.appels.at(-1)).toEqual({ chemin: `${RACINE}/cas/c%2F1/correction`,
      corps: { version: 2, programmeId: "g", installationId: "i-1", debut: "2026-03-01" } });
  });

  it("décide en rappelant la version, sans motif non choisi", async () => {
    // Arrange
    const { http, surveillance } = gateway();

    // Act
    await surveillance.deciderCas("c/1", 2, { etatId: "e2", motifId: "" });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ version: 2, etatId: "e2" });
  });

  it("ne propose que les installations actives", async () => {
    // Arrange
    const { surveillance } = gateway();

    // Act
    const installations = await surveillance.listerInstallations();

    // Assert
    expect(installations).toEqual([{ id: "i-1", code: "HULL", nom: "Hull" }]);
  });

  it("rédige et relit un critère d'exposition avec son délai depuis le retrait (ST-03 bis)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${RACINE}/definitions/d%2F2/versions`]: () => ({ numero: 1 }),
      [`${RACINE}/definitions`]: () => [{ id: "d/2", code: "pav", libelles: { "fr-CA": "PAV" }, programmeId: "p", versions: [
        { numero: 1, criteres: [{ type: "EXPOSITION", valeurs: ["x"], heures: 48, heuresRetrait: 24 }], auteur: "a" }] }],
    });
    const surveillance = new SurveillanceGatewayHttp(http);
    await surveillance.rediger("d/2", [{ type: "EXPOSITION", valeurs: ["x"], heures: 48, heuresRetrait: 24 }]);

    // Act
    const [definition] = await surveillance.listerDefinitions();

    // Assert
    expect(http.appels[0]?.corps).toEqual({ criteres: [{ type: "EXPOSITION", valeurs: ["x"], heures: 48, heuresRetrait: 24 }] });
    expect(definition?.versions[0]?.criteres).toEqual([{ type: "EXPOSITION", valeurs: ["x"], heures: 48, heuresRetrait: 24 }]);
  });
});

describe("SurveillanceGatewayHttp — jeu de référence (ST-31)", () => {
  const JEU = { revision: "r1", definitions: [{ code: "sarm", libelles: { "fr-CA": "SARM" }, etat: "NOUVELLE", manquants: [] }] };

  it("lit le jeu de référence comparé au tenant", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}/jeu-reference`]: () => JEU });

    // Act
    const jeu = await new SurveillanceGatewayHttp(http).lireJeuReference();

    // Assert
    expect(jeu).toEqual(JEU);
  });

  it("lit l'absence de jeu (404) en null", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}/jeu-reference`]: () => {
      throw new ErreurApi(404, "surveillance.jeu-reference.absent", []);
    } });

    // Act
    const jeu = await new SurveillanceGatewayHttp(http).lireJeuReference();

    // Assert
    expect(jeu).toBeNull();
  });

  it("relaie toute autre erreur de lecture", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}/jeu-reference`]: () => {
      throw new ErreurApi(403, "commun.securite.acces-refuse", []);
    } });

    // Act & Assert
    await expect(new SurveillanceGatewayHttp(http).lireJeuReference()).rejects.toThrow(ErreurApi);
  });

  it("importe le jeu et rend le nombre de brouillons", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}/jeu-reference/import`]: () => ({ brouillons: 2 }) });

    // Act
    const brouillons = await new SurveillanceGatewayHttp(http).importerJeuReference();

    // Assert
    expect(brouillons).toBe(2);
    expect(http.appels.at(-1)?.corps).toEqual({});
  });
});
