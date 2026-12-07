import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { PrecautionGatewayHttp } from "./PrecautionGatewayHttp";

const PRECAUTIONS = "/api/v1/patients/p%2F1/precautions";
const PARAMETRES = "/api/v1/precaution/parametres";
const VALEUR = { id: "v", code: "CONTACT", libelles: { "fr-CA": "Contact" }, estEnVigueur: true };

function gateway() {
  const http = new ClientHttpFactice({
    [`${PRECAUTIONS}?page=2&taille=10`]: () => ({ elements: [{ id: "p", installationId: "i", typeId: "t", motifId: "m",
      debut: "2026-11-02T09:00:00" }], page: 2, taille: 20, total: 21, totalPages: 2 }),
    [PRECAUTIONS]: () => ({ id: "p-2" }),
    [`${PRECAUTIONS}/p%2F2/levee`]: () => undefined,
    [PARAMETRES]: (corps?: unknown) => (corps === undefined ? { catalogueTypesId: "k-t", catalogues: [], types: [VALEUR],
      motifs: [], motifsLevee: [] } : undefined),
    "/api/v1/installations": () => [{ id: "i-1", code: "HULL", nom: "Hull", estActive: true },
      { id: "i-2", code: "OLD", nom: "Fermée", estActive: false }],
  });
  return { http, precaution: new PrecautionGatewayHttp(http) };
}

describe("PrecautionGatewayHttp", () => {
  it("lit une page de précautions du patient", async () => {
    // Arrange
    const { precaution } = gateway();

    // Act
    const page = await precaution.lister("p/1", 2);

    // Assert
    expect(page).toEqual({ elements: [{ id: "p", installationId: "i", typeId: "t", motifId: "m", debut: "2026-11-02T09:00:00",
      levee: null, origine: null }], page: 2, totalPages: 2 });
  });

  it("déclare une précaution avec des moments complétés à la seconde", async () => {
    // Arrange
    const { http, precaution } = gateway();

    // Act
    const id = await precaution.declarer("p/1", { installationId: "i", typeId: "t", motifId: "m", debut: "2026-11-02T09:00" });

    // Assert
    expect(id).toBe("p-2");
    expect(http.appels.at(-1)?.corps).toEqual({ installationId: "i", typeId: "t", motifId: "m", debut: "2026-11-02T09:00:00" });
  });

  it("lève une précaution en échappant son identifiant", async () => {
    // Arrange
    const { http, precaution } = gateway();

    // Act
    await precaution.lever("p/1", "p/2", { fin: "2026-11-05T10:00", motifLevee: "l" });

    // Assert
    expect(http.appels.at(-1)).toEqual({ chemin: `${PRECAUTIONS}/p%2F2/levee`, corps: { fin: "2026-11-05T10:00:00", motifLevee: "l" } });
  });

  it("lit les paramètres et ne propose que les installations actives", async () => {
    // Arrange
    const { precaution } = gateway();

    // Act
    const [parametres, installations] = await Promise.all([precaution.lireParametres(), precaution.listerInstallations()]);

    // Assert
    expect(parametres).toEqual({ catalogueTypesId: "k-t", catalogueMotifsId: null, catalogueMotifsLeveeId: null, catalogues: [],
      types: [VALEUR], motifs: [], motifsLevee: [] });
    expect(installations).toEqual([{ id: "i-1", code: "HULL", nom: "Hull" }]);
  });

  it("désigne les catalogues en omettant ceux qui ne le sont pas", async () => {
    // Arrange
    const { http, precaution } = gateway();

    // Act
    await precaution.designer({ catalogueTypesId: "k-t", catalogueMotifsId: null, catalogueMotifsLeveeId: "k-l" });

    // Assert
    expect(http.appels.at(-1)?.corps).toEqual({ catalogueTypesId: "k-t", catalogueMotifsLeveeId: "k-l" });
  });
});
