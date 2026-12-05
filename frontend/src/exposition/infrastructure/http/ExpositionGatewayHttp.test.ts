import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ExpositionGatewayHttp } from "./ExpositionGatewayHttp";

const EN_PLACE = { id: "x/1", typeId: "t", installationId: "i", debut: "2026-03-10T09:00:00", provenance: "SAISIE", declarePar: "moi" };

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/patients/p%2F1/expositions?page=2&taille=10": () => ({ elements: [EN_PLACE, { ...EN_PLACE, id: "x-2", fin: "2026-03-13T07:00:00" }],
      page: 2, totalPages: 2 }),
    "/api/v1/patients/p%2F1/expositions": () => ({ id: "x-9" }),
    "/api/v1/patients/p%2F1/expositions/x%2F1/retrait": () => undefined,
    "/api/v1/expositions/denominateurs?installationId=i&debut=2026-03-01&fin=2026-03-31": () => ({ patientsJours: 22, valeurs: [] }),
    "/api/v1/expositions/denominateurs?installationId=i": () => ({ patientsJours: 0, valeurs: [] }),
    "/api/v1/expositions/parametres": () => ({ catalogues: [], types: [], denombrements: [] }),
    "/api/v1/expositions/parametres/catalogue": () => undefined,
    "/api/v1/expositions/parametres/denombrements": () => undefined,
    "/api/v1/referentiels/designations": () => undefined,
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
  });
  return { http, expositions: new ExpositionGatewayHttp(http) };
}

describe("ExpositionGatewayHttp", () => {
  it("lit les expositions en place et retirées", async () => {
    // Arrange
    const { expositions } = gateway();

    // Act
    const page = await expositions.listerExpositions("p/1", 2);

    // Assert
    expect(page.elements.map((exposition) => exposition.fin)).toEqual([null, "2026-03-13T07:00:00"]);
  });

  it("déclare sans choix vide, retire avec ou sans fin", async () => {
    // Arrange
    const { http, expositions } = gateway();

    // Act
    const resultats = await Promise.all([expositions.declarer("p/1", { typeId: "t", installationId: "", debut: "2026-03-10T09:00",
      chirurgienId: "c-roy", typeChirurgie: "HANCHE" }),
      expositions.retirer("p/1", "x/1", "2026-03-13T07:00"), expositions.retirer("p/1", "x/1", "")]);

    // Assert
    expect(resultats[0]).toBe("x-9");
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ typeId: "t", debut: "2026-03-10T09:00", chirurgienId: "c-roy", typeChirurgie: "HANCHE" }, { fin: "2026-03-13T07:00" }, {}]);
  });

  it("calcule les dénominateurs en n'envoyant que les bornes saisies", async () => {
    // Arrange
    const { expositions } = gateway();

    // Act
    const resultats = await Promise.all([expositions.calculerDenominateurs({ installationId: "i", debut: "2026-03-01", fin: "2026-03-31" }),
      expositions.calculerDenominateurs({ installationId: "i", debut: "", fin: "" })]);

    // Assert
    expect(resultats.map((resultat) => resultat.patientsJours)).toEqual([22, 0]);
  });

  it("lit et écrit les paramètres, lit les installations actives", async () => {
    // Arrange
    const { http, expositions } = gateway();

    // Act
    const [parametres, installations] = await Promise.all([expositions.lireParametres(), expositions.listerInstallations(),
      expositions.designer("k"), expositions.designer(null), expositions.definirDenombrements([{ typeId: "t", mode: "JOURS" }])]);

    // Assert
    expect(parametres).toMatchObject({ catalogueTypesId: null, catalogueChirurgiensId: null, chirurgiens: [] });
    expect(installations).toHaveLength(1);
    expect(http.appels.slice(2).map((appel) => appel.corps)).toEqual([{ catalogueTypesId: "k" }, {},
      { denombrements: [{ typeId: "t", mode: "JOURS" }] }]);
  });

  it("désigne ou retire le catalogue des chirurgiens dans le référentiel (ST-37)", async () => {
    // Arrange
    const { http, expositions } = gateway();

    // Act
    await Promise.all([expositions.designerChirurgiens("k-c"), expositions.designerChirurgiens(null)]);

    // Assert
    expect(http.appels).toEqual([
      { chemin: "/api/v1/referentiels/designations", corps: { role: "exposition.chirurgien", catalogueId: "k-c" } },
      { chemin: "/api/v1/referentiels/designations", corps: { role: "exposition.chirurgien" } }]);
  });

  it("lit le catalogue des chirurgiens désigné et ses valeurs", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/expositions/parametres": () => ({ catalogues: [], types: [], denombrements: [],
      catalogueChirurgiensId: "k-c", chirurgiens: [{ id: "c-roy", code: "C100", libelles: { "fr-CA": "Dre Roy" }, estEnVigueur: true }] }) });

    // Act
    const parametres = await new ExpositionGatewayHttp(http).lireParametres();

    // Assert
    expect(parametres.catalogueChirurgiensId).toBe("k-c");
    expect(parametres.chirurgiens.map((chirurgien) => chirurgien.code)).toEqual(["C100"]);
  });
});
