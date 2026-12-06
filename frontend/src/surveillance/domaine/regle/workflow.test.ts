import { describe, expect, it } from "vitest";
import type { Cas, WorkflowCas } from "../modele/Surveillance";
import { arriveesPossibles, estModifiable, etatCourant, libelleValeur } from "./workflow";

const WORKFLOW: WorkflowCas = { catalogueEtatsId: "k-e", catalogueMotifsId: "k-m", etatInitialId: "a-valider",
  transitions: [{ departId: "a-valider", arriveeId: "confirme" }, { departId: "a-valider", arriveeId: "exclu" },
    { departId: "exclu", arriveeId: "a-valider" }] };
const DECLARE: Cas = { id: "c", patientId: "p", programmeId: "g", installationId: "i", debut: "2026-03-01",
  signaleLe: "2026-03-02T13:00:00Z", origine: { nature: "declaration", auteur: "moi" }, etatId: null, version: 0, acquisition: "INDETERMINEE" };

describe("workflow", () => {
  it("place un cas sans décision dans l'état initial", () => {
    // Act
    const etat = etatCourant(DECLARE, WORKFLOW);

    // Assert
    expect(etat).toBe("a-valider");
  });

  it("propose les arrivées permises depuis l'état de la dernière décision", () => {
    // Act
    const arrivees = arriveesPossibles({ ...DECLARE, etatId: "exclu" }, WORKFLOW);

    // Assert
    expect(arrivees).toEqual(["a-valider"]);
  });

  it("ne propose rien sans workflow configuré", () => {
    // Act
    const arrivees = arriveesPossibles(DECLARE, { ...WORKFLOW, etatInitialId: null });

    // Assert
    expect(arrivees).toEqual([]);
  });

  it.each([[DECLARE, true], [{ ...DECLARE, etatId: "exclu" }, false],
    [{ ...DECLARE, origine: { nature: "detection", numeroVersion: 1 } } as const, false]])(
    "ne corrige qu'un cas déclaré sans décision (%#)", (cas, attendu) => {
      // Act
      const modifiable = estModifiable(cas);

      // Assert
      expect(modifiable).toBe(attendu);
    });

  it("ne corrige jamais un cas repris, même sans état (ST-49, ADR 0053)", () => {
    // Act
    const modifiable = estModifiable({ ...DECLARE, origine: { nature: "reprise", systeme: "SPI", pilote: "pilote-1" } });

    // Assert
    expect(modifiable).toBe(false);
  });

  it.each([["v", "V — Valeur"], ["inconnue", "inconnue"], [null, ""]])("libelle la valeur %s", (id, attendu) => {
    // Act
    const libelle = libelleValeur([{ id: "v", code: "V", libelles: { "fr-CA": "Valeur" }, estEnVigueur: true }], id, "fr-CA");

    // Assert
    expect(libelle).toBe(attendu);
  });
});
