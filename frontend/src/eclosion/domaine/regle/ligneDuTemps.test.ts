import { describe, expect, it } from "vitest";
import type { DetailEclosion } from "../modele/Eclosion";
import { libelleValeur } from "./libelleValeur";
import { ligneDuTemps } from "./ligneDuTemps";

const DETAIL: DetailEclosion = {
  eclosion: { id: "e-1", numero: "ECL-1", categorieId: "c", agentId: null, debut: "2026-03-01", fin: "2026-03-10", lieux: [],
    nombreCas: 2 },
  ouvertePar: "moi", ouverteLe: "2026-03-01T10:00:00Z", mesures: [], cloture: { par: "moi", le: "2026-03-10T10:00:00Z" },
  courbe: [], reprisDe: null,
  cas: [
    { casId: "k-2", patientId: null, installationId: null, debut: null, justification: "Illisible", rattachePar: "moi",
      rattacheLe: "2026-03-10T09:00:00Z" },
    { casId: "k-1", patientId: "p", installationId: "i", debut: "2026-03-01", justification: "Index", rattachePar: "moi",
      rattacheLe: "2026-03-02T09:00:00Z" },
  ],
};

describe("ligneDuTemps", () => {
  it("ordonne ouverture, cas et clôture par date, l'ouverture d'abord à date égale", () => {
    // Act
    const jalons = ligneDuTemps(DETAIL);

    // Assert
    expect(jalons.map((jalon) => `${jalon.nature}:${jalon.date}`)).toEqual(["ouverture:2026-03-01", "cas:2026-03-01",
      "cas:2026-03-10", "cloture:2026-03-10"]);
  });

  it("omet la clôture d'une éclosion ouverte", () => {
    // Act
    const jalons = ligneDuTemps({ ...DETAIL, eclosion: { ...DETAIL.eclosion, fin: null }, cas: [] });

    // Assert
    expect(jalons.map((jalon) => jalon.nature)).toEqual(["ouverture"]);
  });
});

describe("libelleValeur", () => {
  it("libelle une valeur connue et rend l'identifiant d'une valeur retirée", () => {
    // Arrange
    const valeurs = [{ id: "v-1", code: "GASTRO", libelles: { "fr-CA": "Gastroentérite" }, estEnVigueur: true }];

    // Act
    const libelles = [libelleValeur(valeurs, "v-1", "fr-CA"), libelleValeur(valeurs, "v-x", "fr-CA")];

    // Assert
    expect(libelles).toEqual(["GASTRO — Gastroentérite", "v-x"]);
  });
});
