import { describe, expect, it } from "vitest";
import type { ModuleLocataire } from "../modele/Locataire";
import { effetBascule } from "./effetBascule";

const module = (code: string, estActif: boolean, dependances: readonly string[] = [], estSocle = false): ModuleLocataire =>
  ({ code, estSocle, estActif, dependances });

describe("effetBascule", () => {
  it("désactive aussi, de proche en proche, les modules qui requièrent le module désactivé", () => {
    // Arrange
    const modules = [module("integration", true), module("parcours", true, ["integration"]), module("suivi", true, ["parcours"]),
      module("alerte", true), module("identite", true, [], true)];

    // Act
    const effet = effetBascule(modules, "integration", false);

    // Assert
    expect(effet).toEqual({ inactifs: ["integration", "parcours", "suivi"], entraines: ["parcours", "suivi"] });
  });

  it("active aussi les modules requis encore désactivés, en gardant désactivés les autres", () => {
    // Arrange
    const modules = [module("surveillance", false), module("alerte", false, ["surveillance"]), module("eclosion", false, ["surveillance"])];

    // Act
    const effet = effetBascule(modules, "alerte", true);

    // Assert
    expect(effet).toEqual({ inactifs: ["eclosion"], entraines: ["surveillance"] });
  });

  it("n'entraîne rien quand les modules requis sont déjà actifs", () => {
    // Arrange
    const modules = [module("surveillance", true), module("alerte", false, ["surveillance"])];

    // Act
    const effet = effetBascule(modules, "alerte", true);

    // Assert
    expect(effet).toEqual({ inactifs: [], entraines: [] });
  });

  it("ne désactive jamais un module du socle, même requérant", () => {
    // Arrange
    const modules = [module("surveillance", true), module("identite", true, ["surveillance"], true)];

    // Act
    const effet = effetBascule(modules, "surveillance", false);

    // Assert
    expect(effet).toEqual({ inactifs: ["surveillance"], entraines: [] });
  });

  it("supporte un module absent de la liste sans rien entraîner", () => {
    // Arrange
    const modules = [module("alerte", false)];

    // Act
    const effet = effetBascule(modules, "inconnu", true);

    // Assert
    expect(effet).toEqual({ inactifs: ["alerte"], entraines: [] });
  });

  it("ne revisite pas un module déjà atteint dans un cycle de dépendances", () => {
    // Arrange
    const modules = [module("a", true, ["b"]), module("b", true, ["a"])];

    // Act
    const effet = effetBascule(modules, "a", false);

    // Assert
    expect(effet).toEqual({ inactifs: ["a", "b"], entraines: ["b"] });
  });
});
