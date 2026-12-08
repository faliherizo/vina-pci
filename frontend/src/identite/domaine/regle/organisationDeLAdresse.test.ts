import { describe, expect, it } from "vitest";
import { organisationDeLAdresse } from "./organisationDeLAdresse";

describe("organisationDeLAdresse", () => {
  it.each([
    ["sous-domaine d'une organisation", "demo.pci.vinaitsolution.com", "pci.vinaitsolution.com", "demo"],
    ["casse indifférente", "Demo.PCI.vinaitsolution.com", " pci.vinaitsolution.com ", "demo"],
    ["code avec trait d'union", "cisss-outaouais.pci.vinaitsolution.com", "pci.vinaitsolution.com", "cisss-outaouais"],
    ["domaine principal lui-même", "pci.vinaitsolution.com", "pci.vinaitsolution.com", null],
    ["domaine non configuré", "demo.pci.vinaitsolution.com", "", null],
    ["autre domaine", "demo.exemple.com", "pci.vinaitsolution.com", null],
    ["suffixe sans point", "demopci.vinaitsolution.com", "pci.vinaitsolution.com", null],
    ["sous-domaine à plusieurs niveaux", "a.demo.pci.vinaitsolution.com", "pci.vinaitsolution.com", null],
    ["code d'un seul caractère", "d.pci.vinaitsolution.com", "pci.vinaitsolution.com", null],
    ["code commençant par un trait d'union", "-demo.pci.vinaitsolution.com", "pci.vinaitsolution.com", null],
  ] as const)("%s", (_cas, hote, domaine, attendue) => {
    // Act
    const organisation = organisationDeLAdresse(hote, domaine);

    // Assert
    expect(organisation).toBe(attendue);
  });
});
