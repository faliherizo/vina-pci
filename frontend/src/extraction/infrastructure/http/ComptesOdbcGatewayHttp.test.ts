import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ComptesOdbcGatewayHttp } from "./ComptesOdbcGatewayHttp";

const EMIS = { nom: "odbc_0123456789abcdef", motDePasse: "Secret-1" };

describe("ComptesOdbcGatewayHttp (ST-74)", () => {
  it("liste les comptes et crée un compte avec son libellé", async () => {
    // Arrange
    const comptes = { comptes: [], pointAcces: { hote: "bd", port: 5432, base: "pci", schema: "rapports" }, plafond: 5 };
    const http = new ClientHttpFactice({ "/api/v1/extraction/comptes-odbc": (corps) => (corps === undefined ? comptes : EMIS) });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    const [liste, emis] = await Promise.all([gateway.lister(), gateway.creer("Power BI")]);

    // Assert
    expect(liste).toEqual(comptes);
    expect(emis).toEqual(EMIS);
    expect(http.appels.map((appel) => appel.corps)).toContainEqual({ libelle: "Power BI" });
  });

  it("encode le nom du compte dans les chemins de rotation et de révocation", async () => {
    // Arrange
    const http = new ClientHttpFactice({
      "/api/v1/extraction/comptes-odbc/odbc%2F1/renouvellement": () => EMIS,
      "/api/v1/extraction/comptes-odbc/odbc%2F1/revocation": () => undefined,
    });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    const [renouvele] = await Promise.all([gateway.renouveler("odbc/1"), gateway.revoquer("odbc/1")]);

    // Assert
    expect(renouvele).toEqual(EMIS);
    expect(http.appels.map((appel) => appel.chemin)).toEqual(["/api/v1/extraction/comptes-odbc/odbc%2F1/renouvellement",
      "/api/v1/extraction/comptes-odbc/odbc%2F1/revocation"]);
  });
});
