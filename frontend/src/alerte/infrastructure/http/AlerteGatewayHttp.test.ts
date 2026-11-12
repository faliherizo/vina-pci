import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { AlerteGatewayHttp } from "./AlerteGatewayHttp";

const EN_ATTENTE = { id: "a/1", patientId: "p", agentId: "g", installationId: "i", nature: "TRANSFERT", moment: "2026-11-03T10:00:00",
  emiseLe: "2026-11-03T15:00:00Z" };
const ACCUSEE = { ...EN_ATTENTE, id: "a-2", accusePar: "moi", accuseLe: "2026-11-03T16:00:00Z" };
const ACTIF = { id: "po/1", agentId: "g", debut: "2026-10-01", declarePar: "moi" };
const LEVE = { ...ACTIF, id: "po-2", casId: "c", fin: "2026-10-20", motifFinId: "m" };
const INCOMPLET = { ...ACTIF, id: "po-3", fin: "2026-10-20" };
const ACCUSE_INCOMPLET = { ...EN_ATTENTE, id: "a-3", accusePar: "moi" };

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/alertes?enAttente=false&page=1&taille=20": () => ({ elements: [EN_ATTENTE, ACCUSEE, ACCUSE_INCOMPLET], page: 1, totalPages: 1 }),
    "/api/v1/alertes/a%2F1/accuse": () => undefined,
    "/api/v1/patients/p%2F1/portages?page=2&taille=20": () => ({ elements: [ACTIF, LEVE, INCOMPLET], page: 2, totalPages: 2 }),
    "/api/v1/patients/p%2F1/portages": () => ({ id: "po-9" }),
    "/api/v1/patients/p%2F1/portages/po%2F1/levee": () => undefined,
    "/api/v1/alertes/parametres": (corps?: unknown) => (corps === undefined ? { catalogues: [], agents: [], motifsFin: [] } : undefined),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
  });
  return { http, alertes: new AlerteGatewayHttp(http) };
}

describe("AlerteGatewayHttp", () => {
  it("lit l'historique en distinguant les alertes accusées", async () => {
    // Arrange
    const { alertes } = gateway();

    // Act
    const page = await alertes.listerAlertes(1, false);

    // Assert
    expect(page.elements.map((alerte) => alerte.accuse)).toEqual([null, { par: "moi", le: "2026-11-03T16:00:00Z" }, null]);
  });

  it("accuse une alerte", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    await alertes.accuser("a/1");

    // Assert
    expect(http.appels.at(-1)).toEqual({ chemin: "/api/v1/alertes/a%2F1/accuse", corps: {} });
  });

  it("lit les portages actifs et levés", async () => {
    // Arrange
    const { alertes } = gateway();

    // Act
    const page = await alertes.listerPortages("p/1", 2);

    // Assert
    expect(page.elements.map((portage) => [portage.casId, portage.levee])).toEqual([[null, null],
      ["c", { fin: "2026-10-20", motifFinId: "m" }], [null, null]]);
  });

  it("déclare un portage sans transmettre les champs vides", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    const id = await alertes.declarerPortage("p/1", { agentId: "g", debut: "" });

    // Assert
    expect(id).toBe("po-9");
    expect(http.appels.at(-1)?.corps).toEqual({ agentId: "g" });
  });

  it("lève un portage", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    await alertes.leverPortage("p/1", "po/1", { fin: "2026-10-20", motifFinId: "m" });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ fin: "2026-10-20", motifFinId: "m" });
  });

  it("lit les paramètres sans désignation", async () => {
    // Arrange
    const { alertes } = gateway();

    // Act
    const parametres = await alertes.lireParametres();

    // Assert
    expect([parametres.catalogueAgentsId, parametres.catalogueMotifsFinId]).toEqual([null, null]);
  });

  it("désigne sans transmettre les catalogues absents", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    await alertes.designer({ catalogueAgentsId: "k", catalogueMotifsFinId: null });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ catalogueAgentsId: "k" });
  });

  it("ne propose que les installations actives", async () => {
    // Arrange
    const { alertes } = gateway();

    // Act
    const installations = await alertes.listerInstallations();

    // Assert
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
  });
});
