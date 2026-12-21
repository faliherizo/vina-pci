import { describe, expect, it } from "vitest";
import { familleDuModule, ORDRE_FAMILLES } from "./familleDuModule";

describe("familleDuModule", () => {
  it("range un module du socle dans « socle », quel que soit son code", () => {
    // Act
    const famille = familleDuModule("surveillance", true);

    // Assert
    expect(famille).toBe("socle");
  });

  it("range un module connu dans sa famille", () => {
    // Act
    const famille = familleDuModule("laboratoire", false);

    // Assert
    expect(famille).toBe("donnees");
  });

  it("range un module que la console ne connaît pas dans « autres »", () => {
    // Act
    const famille = familleDuModule("nouveau", false);

    // Assert
    expect(famille).toBe("autres");
  });

  it.each(["toString", "constructor", "__proto__"])("range le code « %s » dans « autres », jamais dans une propriété héritée", (code) => {
    // Act
    const famille = familleDuModule(code, false);

    // Assert
    expect(famille).toBe("autres");
  });

  it.each([
    ["surveillance", "surveillance"], ["alerte", "surveillance"], ["eclosion", "surveillance"], ["precaution", "surveillance"],
    ["exposition", "surveillance"], ["evenement", "surveillance"], ["mortalite", "surveillance"],
    ["integration", "donnees"], ["laboratoire", "donnees"], ["parcours", "donnees"], ["transmission", "donnees"],
    ["analytique", "analyse"], ["extraction", "analyse"], ["notification", "analyse"],
  ])("range le module « %s » dans la famille « %s » (ST-65, CA-5)", (code, attendue) => {
    // Act
    const famille = familleDuModule(code, false);

    // Assert
    expect(famille).toBe(attendue);
  });

  it("présente les familles dans l'ordre de la console, socle d'abord et « autres » en dernier", () => {
    // Act
    const ordre = [...ORDRE_FAMILLES];

    // Assert
    expect(ordre).toEqual(["socle", "surveillance", "donnees", "analyse", "autres"]);
  });
});
