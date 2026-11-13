import { describe, expect, it } from "vitest";
import { AuthentificationDeveloppement } from "./AuthentificationDeveloppement";

function jeton(revendications: object): string {
  const charge = btoa(JSON.stringify(revendications)).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  return `entete.${charge}.signature`;
}

describe("AuthentificationDeveloppement", () => {
  it("lit le tenant dans la charge du jeton", () => {
    // Arrange
    const session = new AuthentificationDeveloppement(jeton({ locataire: "0f3c2b1a-0000-4000-8000-00000000d3a0" }));

    // Act
    const locataire = session.locataire();

    // Assert
    expect(locataire).toBe("0f3c2b1a-0000-4000-8000-00000000d3a0");
    expect(session.jeton()).toContain("entete.");
  });

  it("ne désigne aucun tenant si le jeton n'en porte pas", () => {
    // Act
    const locataire = new AuthentificationDeveloppement(jeton({ sub: "u" })).locataire();

    // Assert
    expect(locataire).toBe("");
  });

  it("refuse un jeton illisible", () => {
    // Arrange
    const session = new AuthentificationDeveloppement("illisible");

    // Act & Assert
    expect(() => session.locataire()).toThrow();
  });

  it("reconnaît un jeton de plateforme et ses permissions (ADR 0011)", () => {
    // Arrange
    const session = new AuthentificationDeveloppement(jeton({ portee: "plateforme", permissions: ["plateforme.locataires.lire"] }));

    // Act
    const portee = session.portee();

    // Assert
    expect(portee).toBe("plateforme");
    expect(session.permissionsPlateforme()).toEqual(["plateforme.locataires.lire"]);
  });

  it("ignore les permissions d'un jeton de tenant et celles absentes d'un jeton de plateforme", () => {
    // Arrange
    const tenant = new AuthentificationDeveloppement(jeton({ locataire: "t", permissions: ["patient.lire"] }));

    // Act
    const permissions = tenant.permissionsPlateforme();

    // Assert
    expect(tenant.portee()).toBe("locataire");
    expect(permissions).toEqual([]);
    expect(new AuthentificationDeveloppement(jeton({ portee: "plateforme" })).permissionsPlateforme()).toEqual([]);
  });
});
