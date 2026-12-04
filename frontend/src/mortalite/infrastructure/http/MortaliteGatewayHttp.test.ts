import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { MortaliteGatewayHttp } from "./MortaliteGatewayHttp";

const ORIGINE = { date: "SAISIE", cause: "SAISIE", dateSaisieRemplacee: null, modifiePar: null, modifieLe: null } as const;
const DECES = { id: "d/1", patientId: "p/1", installationId: "i", date: "2026-10-20", cause: "Choc septique", imputabilite: "ATTRIBUABLE",
  declarePar: "moi", declareLe: "2026-10-21T08:00:00Z", origine: ORIGINE };
/** ST-34 : décès reçu de l'ADT, sans cause ni champs nuls de provenance dans la réponse. */
const RECU = { id: "d/1", patientId: "p/1", installationId: "i", date: "2026-10-20", imputabilite: "INDETERMINEE",
  declarePar: "hl7:CLINIBASE", declareLe: "2026-10-21T08:00:00Z", origine: { date: "INTERFACE" } } as const;

function gateway(decesPatient: unknown = { deces: DECES }) {
  const http = new ClientHttpFactice({
    "/api/v1/patients/p%2F1/deces": (corps) => (corps === undefined ? decesPatient : { id: "d-9" }),
    "/api/v1/patients/p%2F1/deces/d%2F1/retrait": () => undefined,
    "/api/v1/patients/p%2F1/deces/d%2F1/complement": () => undefined,
    "/api/v1/mortalite/rapport?debut=2026-10-01&fin=2026-10-31&installationId=i&page=2": () => ({
      totaux: { deces: 1, associes: 1, attribuables: 1 },
      lignes: { elements: [{ deces: DECES, portages: [{ agentId: "a", debut: "2026-09-01" }],
        diagnostics: [{ casId: "c", programmeId: "g", debut: "2026-10-05", nosocomial: true }], associe: true }], page: 2, taille: 20, total: 21, totalPages: 2 } }),
    "/api/v1/mortalite/rapport?page=1": () => ({ totaux: { deces: 0, associes: 0, attribuables: 0 },
      lignes: { elements: [], page: 1, taille: 20, total: 0, totalPages: 0 } }),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
    "/api/v1/alertes/parametres": () => ({ agents: [{ id: "a", code: "SARM", libelles: { "fr-CA": "SARM" }, estEnVigueur: true }], motifsFin: [] }),
    "/api/v1/surveillance/parametres": () => ({ valeurs: { programmes: [{ id: "g", code: "BACT", libelles: { "fr-CA": "Bactériémie" }, estEnVigueur: true }] } }),
  });
  return { http, mortalite: new MortaliteGatewayHttp(http) };
}

describe("MortaliteGatewayHttp", () => {
  it("lit le décès actif du patient", async () => {
    // Arrange
    const { mortalite } = gateway();

    // Act
    const deces = await mortalite.lireDeces("p/1");

    // Assert
    expect(deces).toEqual(DECES);
  });

  it("rend nulles la cause et la provenance absentes d'un décès reçu de l'ADT (ST-34)", async () => {
    // Arrange
    const { mortalite } = gateway({ deces: RECU });

    // Act
    const deces = await mortalite.lireDeces("p/1");

    // Assert
    expect(deces).toEqual({ ...RECU, cause: null, origine: { date: "INTERFACE", cause: null, dateSaisieRemplacee: null, modifiePar: null,
      modifieLe: null } });
  });

  it("complète le décès sans transmettre les champs vides (ST-34)", async () => {
    // Arrange
    const { http, mortalite } = gateway();

    // Act
    await mortalite.completer("p/1", "d/1", { cause: "", imputabilite: "ATTRIBUABLE" });

    // Assert
    expect(http.appels.map((appel) => [appel.chemin, appel.corps])).toEqual([["/api/v1/patients/p%2F1/deces/d%2F1/complement",
      { imputabilite: "ATTRIBUABLE" }]]);
  });

  it.each([[{ deces: null }], [{}]])("lit l'absence de décès (%j)", async (reponse) => {
    // Arrange
    const { mortalite } = gateway(reponse);

    // Act
    const deces = await mortalite.lireDeces("p/1");

    // Assert
    expect(deces).toBeNull();
  });

  it("déclare sans transmettre les champs vides, puis retire avec un corps vide", async () => {
    // Arrange
    const { http, mortalite } = gateway();

    // Act
    const resultats = await Promise.all([mortalite.declarer("p/1", { installationId: "", date: "2026-10-20", cause: "Choc", imputabilite: "INDETERMINEE" }),
      mortalite.retirer("p/1", "d/1")]);

    // Assert
    expect(resultats[0]).toBe("d-9");
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ date: "2026-10-20", cause: "Choc", imputabilite: "INDETERMINEE" }, {}]);
  });

  it("produit le rapport filtré et paginé, diagnostics nosocomiaux compris", async () => {
    // Arrange
    const { mortalite } = gateway();

    // Act
    const rapport = await mortalite.rapporter({ debut: "2026-10-01", fin: "2026-10-31", installationId: "i", page: 2 });

    // Assert
    expect(rapport.totaux).toEqual({ deces: 1, associes: 1, attribuables: 1 });
    expect(rapport.elements[0]?.estAssocie).toBe(true);
    expect(rapport.elements[0]?.diagnostics).toEqual([{ casId: "c", programmeId: "g", debut: "2026-10-05", estNosocomial: true }]);
    expect([rapport.page, rapport.totalPages]).toEqual([2, 2]);
  });

  it("n'envoie ni borne ni installation vides", async () => {
    // Arrange
    const { mortalite } = gateway();

    // Act
    const rapport = await mortalite.rapporter({ debut: "", fin: "", installationId: "", page: 1 });

    // Assert
    expect(rapport.elements).toEqual([]);
  });

  it("lit les installations actives, les agents et les programmes du tenant", async () => {
    // Arrange
    const { mortalite } = gateway();

    // Act
    const [installations, agents, programmes] = await Promise.all([mortalite.listerInstallations(), mortalite.listerAgents(),
      mortalite.listerProgrammes()]);

    // Assert
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
    expect(agents).toEqual([{ id: "a", code: "SARM", libelles: { "fr-CA": "SARM" } }]);
    expect(programmes).toEqual([{ id: "g", code: "BACT", libelles: { "fr-CA": "Bactériémie" } }]);
  });
});
