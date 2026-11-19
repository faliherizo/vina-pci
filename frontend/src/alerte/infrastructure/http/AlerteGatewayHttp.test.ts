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

const CONTACT = { patientId: "p-2", minutes: 90, estSuivi: false, expositions: [
  { installationId: "i", uniteId: "u-urg", debut: "2026-11-02T08:00:00", fin: "2026-11-02T09:00:00", minutes: 60 },
  { installationId: "i", uniteId: "u-retiree", debut: "2026-11-02T10:00:00", fin: "2026-11-02T10:30:00", minutes: 30 }] };

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/alertes?enAttente=false&page=1&taille=10": () => ({ elements: [EN_ATTENTE, ACCUSEE, ACCUSE_INCOMPLET], page: 1, totalPages: 1 }),
    "/api/v1/alertes/a%2F1/accuse": () => undefined,
    "/api/v1/patients/p%2F1/portages?page=2&taille=10": () => ({ elements: [ACTIF, LEVE, INCOMPLET], page: 2, totalPages: 2 }),
    "/api/v1/patients/p%2F1/portages": () => ({ id: "po-9" }),
    "/api/v1/patients/p%2F1/portages/po%2F1/levee": () => undefined,
    "/api/v1/alertes/parametres": (corps?: unknown) => (corps === undefined ? { catalogues: [], agents: [], motifsFin: [] } : undefined),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
    "/api/v1/installations/i/unites": () => [{ id: "u-urg", code: "URG", nom: "Urgence" }],
    "/api/v1/alertes/contacts?patient=p%2F1&debut=2026-11-01T00%3A00%3A00&fin=2026-11-02T23%3A59%3A59": () => [CONTACT],
    "/api/v1/alertes/contacts?patient=p%2F1&debut=2026-11-01T00%3A00%3A00&fin=2026-11-02T23%3A59%3A59&minutesMinimales=15": () => [],
    "/api/v1/alertes/contacts/suivis": () => ({ crees: 2 }),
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

  it("recherche les contacts sur des journées entières et libelle les unités des seules installations concernées", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    const contacts = await alertes.rechercherContacts("p/1", { debut: "2026-11-01", fin: "2026-11-02", minutesMinimales: "" });

    // Assert
    expect(contacts).toEqual([{ patientId: "p-2", minutes: 90, estSuivi: false, expositions: [
      { unite: "URG — Urgence", debut: "2026-11-02T08:00:00", fin: "2026-11-02T09:00:00", minutes: 60 },
      { unite: "u-retiree", debut: "2026-11-02T10:00:00", fin: "2026-11-02T10:30:00", minutes: 30 }] }]);
    expect(http.appels.map((appel) => appel.chemin)).not.toContain("/api/v1/installations");
  });

  it("transmet la durée minimale saisie", async () => {
    // Arrange
    const { alertes } = gateway();

    // Act
    const contacts = await alertes.rechercherContacts("p/1", { debut: "2026-11-01", fin: "2026-11-02", minutesMinimales: "15" });

    // Assert
    expect(contacts).toEqual([]);
  });

  it("met des contacts sous suivi sans transmettre l'agent vide", async () => {
    // Arrange
    const { http, alertes } = gateway();

    // Act
    const crees = await alertes.mettreSousSuivi({ patients: ["p-2", "p-3"], agentId: "", debut: "2026-11-02" });

    // Assert
    expect(crees).toBe(2);
    expect(http.appels.at(-1)?.corps).toEqual({ patients: ["p-2", "p-3"], debut: "2026-11-02" });
  });
});
