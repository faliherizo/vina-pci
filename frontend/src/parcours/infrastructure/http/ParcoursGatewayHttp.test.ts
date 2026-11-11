import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ParcoursGatewayHttp } from "./ParcoursGatewayHttp";

const SEJOUR = { id: "s-1", installationId: "i-hull", numeroVisite: "V-1", admisLe: "2026-11-02T08:30:00", uniteCouranteId: "u-med",
  mouvements: [{ uniteId: "u-urg", debut: "2026-11-02T08:30:00", nature: "ADMISSION" },
    { uniteId: "u-med", debut: "2026-11-03T10:00:00", nature: "TRANSFERT", annuleLe: null },
    { uniteId: "u-retiree", debut: "2026-11-04T10:00:00", nature: "TRANSFERT", annuleLe: "2026-11-04T11:00:00" }] };

function gateway(sejours: readonly unknown[]) {
  const http = new ClientHttpFactice({
    "/api/v1/patients/p%2F1/sejours": () => sejours,
    "/api/v1/installations": () => [{ id: "i-hull", code: "HULL", nom: "Hull" }],
    "/api/v1/installations/i-hull/unites": () => [{ id: "u-urg", code: "URG", nom: "Urgence" }, { id: "u-med", code: "MED", nom: "Médecine" }],
    "/api/v1/installations/i-autre/unites": () => [],
  });
  return { http, parcours: new ParcoursGatewayHttp(http) };
}

describe("ParcoursGatewayHttp", () => {
  it("libelle les installations et les unités des séjours", async () => {
    // Arrange
    const { parcours } = gateway([SEJOUR]);

    // Act
    const sejours = await parcours.listerSejours("p/1");

    // Assert
    expect(sejours).toEqual([{ id: "s-1", installation: "HULL — Hull", numeroVisite: "V-1", admisLe: "2026-11-02T08:30:00",
      sortiLe: null, uniteCourante: "MED — Médecine", mouvements: [
        { unite: "URG — Urgence", debut: "2026-11-02T08:30:00", nature: "ADMISSION", annuleLe: null },
        { unite: "MED — Médecine", debut: "2026-11-03T10:00:00", nature: "TRANSFERT", annuleLe: null },
        { unite: "u-retiree", debut: "2026-11-04T10:00:00", nature: "TRANSFERT", annuleLe: "2026-11-04T11:00:00" }] }]);
  });

  it("garde l'identifiant d'une installation hors de la liste et l'absence d'unité courante après la sortie", async () => {
    // Arrange
    const { parcours } = gateway([{ ...SEJOUR, installationId: "i-autre", sortiLe: "2026-11-05T11:30:00", uniteCouranteId: null }]);

    // Act
    const [sejour] = await parcours.listerSejours("p/1");

    // Assert
    expect(sejour).toMatchObject({ installation: "i-autre", sortiLe: "2026-11-05T11:30:00", uniteCourante: null });
  });

  it("ne lit aucun libellé pour un patient sans séjour", async () => {
    // Arrange
    const { http, parcours } = gateway([]);

    // Act
    const sejours = await parcours.listerSejours("p/1");

    // Assert
    expect(sejours).toEqual([]);
    expect(http.appels).toHaveLength(1);
  });
});
