import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { BilletsPlateformeGatewayHttp } from "./BilletsPlateformeGatewayHttp";

const RACINE = "/api/v1/plateforme/billets";

describe("BilletsPlateformeGatewayHttp (ST-68, contrat de la fiche)", () => {
  it("lit la file sans filtre : seuls la page et la taille sont transmises", async () => {
    // Arrange
    const http = new ClientHttpFactice({ [`${RACINE}?page=1&taille=20`]: () => ({ elements: [], page: 1, taille: 20, total: 0, totalPages: 0 }) });
    const billets = new BilletsPlateformeGatewayHttp(http);

    // Act
    const page = await billets.file({ priorite: null, statut: null, ouverts: false }, 1);

    // Assert
    expect(page.total).toBe(0);
  });

  it("lit la file filtrée par priorité, statut et billets ouverts", async () => {
    // Arrange
    const chemin = `${RACINE}?priorite=P1&statut=NOUVEAU&ouverts=true&page=3&taille=20`;
    const http = new ClientHttpFactice({ [chemin]: () => ({ elements: [], page: 3, taille: 20, total: 0, totalPages: 0 }) });
    const billets = new BilletsPlateformeGatewayHttp(http);

    // Act
    await billets.file({ priorite: "P1", statut: "NOUVEAU", ouverts: true }, 3);

    // Assert
    expect(http.appels.map((appel) => appel.chemin)).toEqual([chemin]);
  });

  it("lit la synthèse, un billet et sa capture ; répond, reclasse et change le statut", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${RACINE}/synthese`]: () => ({ ouvertsParPriorite: { P1: 1, P2: 0, P3: 0, P4: 0 }, enRetard: 1 }),
      [`${RACINE}/b-1`]: () => ({ id: "b-1" }),
      [`${RACINE}/b-1/capture`]: () => "png",
      [`${RACINE}/b-1/messages`]: () => undefined,
      [`${RACINE}/b-1/priorite`]: () => undefined,
      [`${RACINE}/b-1/statut`]: () => undefined,
    });
    const billets = new BilletsPlateformeGatewayHttp(http);

    // Act
    const [synthese, billet, capture] = await Promise.all([billets.synthese(), billets.billet("b-1"), billets.capture("b-1"),
      billets.repondreAuDemandeur("b-1", { texte: "Corrigé", attendreDemandeur: true }), billets.reclasser("b-1", "P3"),
      billets.changerStatut("b-1", "RESOLU")]);

    // Assert
    expect(synthese.enRetard).toBe(1);
    expect(billet.id).toBe("b-1");
    expect(capture).toMatch(/^data:/);
    expect(http.appels.filter((appel) => appel.corps !== undefined).map((appel) => appel.corps)).toEqual([
      { texte: "Corrigé", attendreDemandeur: true }, { priorite: "P3" }, { statut: "RESOLU" }]);
  });
});
