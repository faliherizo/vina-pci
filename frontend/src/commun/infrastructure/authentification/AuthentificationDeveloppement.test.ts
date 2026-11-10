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
});
