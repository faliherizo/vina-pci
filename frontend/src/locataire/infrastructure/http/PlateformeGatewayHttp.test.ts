import { describe, expect, it } from "vitest";
import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { PlateformeGatewayHttp } from "./PlateformeGatewayHttp";

const RACINE = "/api/v1/plateforme/locataires";

describe("PlateformeGatewayHttp", () => {
  it("lit le registre et une fiche, inscrit, suspend, réactive, demande et approuve une destruction", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${RACINE}?page=1&taille=20`]: () => ({ elements: [], page: 1, totalPages: 0, total: 0 }),
      [RACINE]: () => ({ id: "t-1" }),
      [`${RACINE}/t-1`]: () => ({ id: "t-1", code: "cisss" }),
      [`${RACINE}/t-1/suspension`]: () => undefined,
      [`${RACINE}/t-1/reactivation`]: () => undefined,
      [`${RACINE}/t-1/destruction`]: (corps) => (corps === undefined ? { demandeur: "a", motif: "m", demandeeLe: "d", attestation: null }
        : undefined),
      [`${RACINE}/t-1/destruction/approbation`]: () => undefined,
    });
    const plateforme = new PlateformeGatewayHttp(http);

    // Act
    const [registre, id, fiche, destruction] = await Promise.all([plateforme.lister(1), plateforme.inscrire({ code: "cisss", nom: "CISSS",
      languesActives: ["fr-CA"], fuseauHoraire: "America/Toronto", administrateurInitial: "admin" }), plateforme.lire("t-1"),
    plateforme.destruction("t-1"), plateforme.suspendre("t-1", "Fin du contrat signé"), plateforme.reactiver("t-1"),
    plateforme.demanderDestruction("t-1", "Fin du contrat signé", "cisss"), plateforme.approuverDestruction("t-1")]);

    // Assert
    expect(registre.total).toBe(0);
    expect(id).toBe("t-1");
    expect(fiche.code).toBe("cisss");
    expect(destruction?.demandeur).toBe("a");
    expect(http.appels.filter((appel) => appel.chemin === `${RACINE}/t-1/destruction` && appel.corps !== undefined)
      .map((appel) => appel.corps)).toEqual([{ motif: "Fin du contrat signé", codeConfirmation: "cisss" }]);
  });

  it("rend null tant qu'aucune destruction n'est demandée et propage les autres erreurs", async () => {
    // Arrange
    const refus: ClientHttp = {
      lire: (chemin: string) => Promise.reject(new ErreurApi(chemin.includes("t-404") ? 404 : 403, "x", [])),
      envoyer: () => Promise.reject(new Error("inattendu")),
      telecharger: () => Promise.reject(new Error("inattendu")),
    };
    const plateforme = new PlateformeGatewayHttp(refus);

    // Act
    const absente = await plateforme.destruction("t-404");

    // Assert
    expect(absente).toBeNull();
    await expect(plateforme.destruction("t-403")).rejects.toBeInstanceOf(ErreurApi);
  });

  it("lit les modules d'un tenant puis désactive ceux désignés (MT-10 a)", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      [`${RACINE}/t-1/modules`]: (corps) => (corps === undefined ? [{ code: "alerte", estSocle: false, estActif: true, dependances: [] }]
        : undefined),
    });
    const plateforme = new PlateformeGatewayHttp(http);

    // Act
    const [modules] = await Promise.all([plateforme.modules("t-1"), plateforme.definirModules("t-1", ["alerte"])]);

    // Assert
    expect(modules).toEqual([{ code: "alerte", estSocle: false, estActif: true, dependances: [] }]);
    expect(http.appels.find((appel) => appel.corps !== undefined)?.corps).toEqual({ inactifs: ["alerte"] });
  });
});

