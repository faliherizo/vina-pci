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
    [`${INTEGRATION}/ecouteurs`]: () => [{ connecteur: "C", port: 2575, chiffre: true, mutuel: false, aLEcoute: true, connexionsActives: 2,
      dernierMessage: "2026-11-20T15:04:05Z" }, { connecteur: "D", port: 2576, chiffre: false, mutuel: false, aLEcoute: false,
      connexionsActives: 0 }],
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
      typeProvincial: null, estInstallationParMessage: false, estActif: true }]);
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
    expect(types).toEqual(["DOSSIER"]);
  });

  it("crée un connecteur sans transmettre les champs vides", async () => {
    // Arrange
    const { http, integration } = gateway();

    // Act
    const id = await integration.creerConnecteur({ code: " C ", nom: "N", systemeSource: "S", installationId: "i",
      typeDossier: "DOSSIER", typeProvincial: "", estInstallationParMessage: false });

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

  it("lit les écouteurs MLLP, dernier message absent rendu nul (ST-15)", async () => {
    // Arrange
    const { integration } = gateway();

    // Act
    const ecouteurs = await integration.listerEcouteurs();

    // Assert
    expect(ecouteurs).toEqual([{ connecteur: "C", port: 2575, estChiffre: true, estMutuel: false, estALEcoute: true, connexionsActives: 2,
      dernierMessage: "2026-11-20T15:04:05Z" }, { connecteur: "D", port: 2576, estChiffre: false, estMutuel: false, estALEcoute: false,
      connexionsActives: 0, dernierMessage: null }]);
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

  it("charge un lot de migration et lit l'historique des rapports (ST-10)", async () => {
    // Arrange
    const rapport = { id: "l-1", connecteur: "C", chargeLe: "2026-11-18T13:00:00Z", lus: 2, traites: 1, sansEffet: 0, doublons: 0, rejetes: 1,
      tauxRejet: 50, causes: [] };
    const http = new ClientHttpFactice({
      [`${INTEGRATION}/connecteurs/C%2F1/lots`]: () => rapport,
      [`${INTEGRATION}/lots?page=1&taille=10`]: () => ({ elements: [rapport], page: 1, totalPages: 1, total: 1 }),
    });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    const [charge, page] = await Promise.all([integration.chargerLot("C/1", "MSH|...", null), integration.listerLots(1)]);

    // Assert
    expect(charge).toEqual(rapport);
    expect(page.total).toBe(1);
    expect(http.appels[0]?.corps).toEqual({ contenu: "MSH|..." });
  });

  it("transmet un CSV avec son format et sa description (ST-29)", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/integration/connecteurs/C/lots": () => ({}) });
    const integration = new IntegrationGatewayHttp(http);
    const description = { separateur: ";", colonnes: { EVENEMENT: "mvt" }, evenements: { A01: "ADM" }, formatMoment: "yyyy",
      formatNaissance: "yyyy" };

    // Act
    await integration.chargerLot("C", "mvt\nADM", description);

    // Assert
    expect(http.appels[0]?.corps).toEqual({ contenu: "mvt\nADM", format: "CSV", description });
  });

  it("reprend des portages au gabarit sans transmettre de description (ST-47, CA-2)", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${INTEGRATION}/reprises/portages`]: () => ({ id: "r-1" }) });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    await integration.reprendre("PORTAGE", { contenu: "identifiant", typeIdentifiant: "DOSSIER", systemeSource: "SPI", description: null, depuis: null, agents: [] });

    // Assert
    expect(http.appels[0]?.corps).toEqual({ contenu: "identifiant", typeIdentifiant: "DOSSIER", systemeSource: "SPI", depuis: null, agents: [] });
  });

  it("reprend des portages décrits avec leur description (ST-47, CA-3)", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${INTEGRATION}/reprises/portages`]: () => ({ id: "r-1" }) });
    const integration = new IntegrationGatewayHttp(http);
    const demande = { contenu: "dossier", typeIdentifiant: "DOSSIER", systemeSource: "SPI",
      description: { separateur: ";", colonnes: { IDENTIFIANT: "dossier" }, formatDate: "dd/MM/yyyy" }, depuis: "2011-01-01",
      agents: ["SARM"] };

    // Act
    await integration.reprendre("PORTAGE", demande);

    // Assert
    expect(http.appels[0]?.corps).toEqual(demande);
  });

  it("lit le gabarit, l'historique des reprises et les lignes rejetées d'une reprise (ST-47)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${INTEGRATION}/reprises/gabarit`]: () => "identifiant,agent,debut,fin,motif_fin",
      [`${INTEGRATION}/reprises?page=2&taille=10`]: () => ({ elements: [], page: 2, totalPages: 2, total: 11 }),
      [`${INTEGRATION}/reprises/r%2F1/rejets?page=1&taille=10`]: () => ({ elements: [{ ligne: 3, code: "c" }], page: 1, totalPages: 1,
        total: 1 }),
    });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    const [gabarit, reprises, rejets] = await Promise.all([integration.telechargerGabaritReprise("PORTAGE"), integration.listerReprises(2),
      integration.listerRejetsReprise("r/1", 1)]);

    // Assert
    expect(gabarit.nom).toBe("gabarit");
    expect(reprises.total).toBe(11);
    expect(rejets.elements).toEqual([{ ligne: 3, code: "c" }]);
  });

  it("reprend des cas et lit leur gabarit à leurs propres adresses (ST-49)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${INTEGRATION}/reprises/cas`]: () => ({ id: "r-3" }),
      [`${INTEGRATION}/reprises/cas/gabarit`]: () => "identifiant,installation,programme,etat,debut",
    });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    const [reprise, gabarit] = await Promise.all([integration.reprendre("CAS", { contenu: "identifiant", typeIdentifiant: "DOSSIER",
      systemeSource: "SPI", description: null, depuis: null, agents: [] }), integration.telechargerGabaritReprise("CAS")]);

    // Assert
    expect(reprise.id).toBe("r-3");
    expect(gabarit.nom).toBe("gabarit");
    expect(http.appels.map((appel) => appel.chemin)).toEqual([`${INTEGRATION}/reprises/cas`, `${INTEGRATION}/reprises/cas/gabarit`]);
  });

  it("reprend des éclosions et lit leur gabarit à leurs propres adresses (ST-50)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${INTEGRATION}/reprises/eclosions`]: () => ({ id: "r-4" }),
      [`${INTEGRATION}/reprises/eclosions/gabarit`]: () => "numero,installations,categorie,agent,mesures,debut,cloture",
    });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    const [reprise, gabarit] = await Promise.all([integration.reprendre("ECLOSION", { contenu: "numero", typeIdentifiant: "",
      systemeSource: "SPI", description: null, depuis: null, agents: [] }), integration.telechargerGabaritReprise("ECLOSION")]);

    // Assert
    expect(reprise.id).toBe("r-4");
    expect(gabarit.nom).toBe("gabarit");
    expect(http.appels.map((appel) => appel.chemin)).toEqual([`${INTEGRATION}/reprises/eclosions`,
      `${INTEGRATION}/reprises/eclosions/gabarit`]);
  });

  it("reprend des précautions et lit leur gabarit à leurs propres adresses (ST-48)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${INTEGRATION}/reprises/precautions`]: () => ({ id: "r-2" }),
      [`${INTEGRATION}/reprises/precautions/gabarit`]: () => "identifiant,installation,type,motif,debut,fin,motif_levee",
    });
    const integration = new IntegrationGatewayHttp(http);

    // Act
    const [reprise, gabarit] = await Promise.all([integration.reprendre("PRECAUTION", { contenu: "identifiant", typeIdentifiant: "DOSSIER",
      systemeSource: "SPI", description: null, depuis: null, agents: [] }), integration.telechargerGabaritReprise("PRECAUTION")]);

    // Assert
    expect(reprise.id).toBe("r-2");
    expect(gabarit.nom).toBe("gabarit");
    expect(http.appels.map((appel) => appel.chemin)).toEqual([`${INTEGRATION}/reprises/precautions`,
      `${INTEGRATION}/reprises/precautions/gabarit`]);
  });
});
