import { describe, expect, it } from "vitest";
import { requetePowerQuery } from "./requetePowerQuery";

describe("requetePowerQuery (ST-45)", () => {
  it("lit le flux des cas avec la clé en en-tête, jamais dans l'adresse", () => {
    // Act
    const requete = requetePowerQuery("https://pci.exemple", "pci_ext_fictive");

    // Assert
    expect(requete).toContain('Web.Contents("https://pci.exemple/api/v1/analytique/flux/cas",');
    expect(requete).toContain('Authorization = "Bearer pci_ext_fictive"');
    expect(requete.split("\n")[1]).not.toContain("pci_ext_fictive");
  });
});
