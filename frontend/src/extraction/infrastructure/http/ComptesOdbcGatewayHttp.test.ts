import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { ComptesOdbcGatewayHttp } from "./ComptesOdbcGatewayHttp";

const EMIS = { nom: "odbc_0123456789abcdef", motDePasse: "Secret-1" };

describe("ComptesOdbcGatewayHttp (ST-74)", () => {
  it("liste les comptes et crée un compte avec son libellé", async () => {
    // Arrange
    const comptes = { comptes: [], pointAcces: { hote: "bd", port: 5432, base: "pci", schema: "rapports" }, plafond: 5,
      modesOfferts: ["MOT_DE_PASSE"] };
    const http = new ClientHttpFactice({ "/api/v1/extraction/comptes-odbc": (corps) => (corps === undefined ? comptes : EMIS) });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    const [liste, emis] = await Promise.all([gateway.lister(), gateway.creer("Power BI")]);

    // Assert
    expect(liste).toEqual(comptes);
    expect(emis).toEqual(EMIS);
    expect(http.appels.map((appel) => appel.corps)).toContainEqual({ libelle: "Power BI" });
  });

  it("encode le nom du compte dans le chemin de rotation", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/extraction/comptes-odbc/odbc%2F1/renouvellement": () => EMIS });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    const renouvele = await gateway.renouveler("odbc/1");

    // Assert
    expect(renouvele).toEqual(EMIS);
    expect(http.appels.map((appel) => appel.chemin)).toEqual(["/api/v1/extraction/comptes-odbc/odbc%2F1/renouvellement"]);
  });

  it("révoque par le corps, sans le nom dans l'URL (ST-77)", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/extraction/comptes-odbc/revocation": () => undefined });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    await gateway.revoquer("analyste@organisme.ca");

    // Assert
    expect(http.appels).toEqual([expect.objectContaining({ chemin: "/api/v1/extraction/comptes-odbc/revocation",
      corps: { nom: "analyste@organisme.ca" } })]);
  });

  it("rattache une identité Entra avec son libellé (ST-77)", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/extraction/comptes-odbc/identites-entra": () => ({ nom: "analyste@organisme.ca" }) });
    const gateway = new ComptesOdbcGatewayHttp(http);

    // Act
    const rattache = await gateway.rattacher("analyste@organisme.ca", "Power BI");

    // Assert
    expect(rattache).toEqual({ nom: "analyste@organisme.ca" });
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ identite: "analyste@organisme.ca", libelle: "Power BI" }]);
  });
});
