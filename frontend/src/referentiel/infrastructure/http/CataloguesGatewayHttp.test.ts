import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { CataloguesGatewayHttp } from "./CataloguesGatewayHttp";

const BASE = "/api/v1/referentiels/catalogues";
const VALEUR = { id: "v", catalogueId: "c/1", code: "SARM", libelles: { "fr-CA": "SARM" }, ordre: 0, effetDu: "2020-01-01", estEnVigueur: true };
const CORRESPONDANCE = { id: "k", catalogueId: "c/1", systemeSource: "SIL-P", codeSource: "MRSA", valeurId: "v", codeValeur: "SARM",
  effetDu: "2020-01-01", estEnVigueur: true };

function page<T>(element: T) {
  return { elements: [element], page: 1, taille: 20, total: 1, totalPages: 1 };
}

function gateway() {
  const http = new ClientHttpFactice({
    [BASE]: (corps?: unknown) => (corps === undefined ? [{ id: "c/1", code: "pathogene", libelles: { "fr-CA": "Pathogènes" } }]
      : { id: "nouveau" }),
    [`${BASE}/c%2F1/valeurs?page=2&taille=10`]: () => page(VALEUR),
    [`${BASE}/c%2F1/valeurs?enVigueurLe=2026-11-10&taille=100`]: () => page(VALEUR),
    [`${BASE}/c%2F1/valeurs`]: () => ({ id: "v-2" }),
    [`${BASE}/c%2F1/valeurs/v%2F2/retrait`]: () => undefined,
    [`${BASE}/c%2F1/correspondances?page=1&taille=10`]: () => page(CORRESPONDANCE),
    [`${BASE}/c%2F1/correspondances`]: () => ({ id: "k-2" }),
  });
  return { http, catalogues: new CataloguesGatewayHttp(http) };
}

describe("CataloguesGatewayHttp", () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ["Date"] });
    vi.setSystemTime(new Date("2026-11-10T15:00:00Z"));
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it("lit les catalogues du tenant", async () => {
    // Arrange
    const { catalogues } = gateway();

    // Act
    const liste = await catalogues.listerCatalogues();

    // Assert
    expect(liste).toEqual([{ id: "c/1", code: "pathogene", libelles: { "fr-CA": "Pathogènes" } }]);
  });

  it("crée un catalogue et renvoie son identifiant", async () => {
    // Arrange
    const { http, catalogues } = gateway();

    // Act
    const id = await catalogues.creerCatalogue({ code: "pathogene", libelles: { francais: "Pathogènes", anglais: "" } });

    // Assert
    expect(id).toBe("nouveau");
    expect(http.appels).toEqual([{ chemin: BASE, corps: { code: "pathogene", libelles: { "fr-CA": "Pathogènes" } } }]);
  });

  it("lit une page des valeurs en encodant l'identifiant du catalogue", async () => {
    // Arrange
    const { catalogues } = gateway();

    // Act
    const resultat = await catalogues.listerValeurs("c/1", 2);

    // Assert
    expect(resultat).toEqual({ elements: [{ ...VALEUR, effetAu: null }], page: 1, totalPages: 1 });
  });

  it("lit les valeurs en vigueur aujourd'hui", async () => {
    // Arrange
    const { catalogues } = gateway();

    // Act
    const valeurs = await catalogues.listerValeursEnVigueur("c/1");

    // Assert
    expect(valeurs).toEqual([{ ...VALEUR, effetAu: null }]);
  });

  it("ajoute une valeur et renvoie son identifiant", async () => {
    // Arrange
    const { http, catalogues } = gateway();

    // Act
    const id = await catalogues.creerValeur("c/1", { code: "ERV", libelles: { francais: "ERV", anglais: "VRE" }, ordre: "", effetDu: "" });

    // Assert
    expect(id).toBe("v-2");
    expect(http.appels).toEqual([{ chemin: `${BASE}/c%2F1/valeurs`, corps: { code: "ERV", libelles: { "fr-CA": "ERV", "en-CA": "VRE" } } }]);
  });

  it("retire une valeur à une date", async () => {
    // Arrange
    const { http, catalogues } = gateway();

    // Act
    await catalogues.retirerValeur("c/1", "v/2", "2026-01-01");

    // Assert
    expect(http.appels).toEqual([{ chemin: `${BASE}/c%2F1/valeurs/v%2F2/retrait`, corps: { date: "2026-01-01" } }]);
  });

  it("lit une page des correspondances", async () => {
    // Arrange
    const { catalogues } = gateway();

    // Act
    const resultat = await catalogues.listerCorrespondances("c/1", 1);

    // Assert
    expect(resultat.elements).toEqual([{ ...CORRESPONDANCE, effetAu: null }]);
  });

  it("crée une correspondance et renvoie son identifiant", async () => {
    // Arrange
    const { http, catalogues } = gateway();

    // Act
    const id = await catalogues.creerCorrespondance("c/1", { systemeSource: "SIL-P", codeSource: "MRSA", valeurId: "v", effetDu: "" });

    // Assert
    expect(id).toBe("k-2");
    expect(http.appels).toEqual([{ chemin: `${BASE}/c%2F1/correspondances`,
      corps: { systemeSource: "SIL-P", codeSource: "MRSA", valeurId: "v" } }]);
  });
});
