import { describe, expect, it } from "vitest";
import type { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import { PARAMETRES_SANS_DESIGNATION, SurveillanceMemoire } from "./SurveillanceMemoire";

const SAISIE = { programmeId: "g", installationId: "i", debut: "2026-03-01" };
const CHOIX = { etatId: "e2", motifId: "m" };

async function avecUnCas(): Promise<{ memoire: SurveillanceMemoire; id: string }> {
  const memoire = new SurveillanceMemoire();
  const id = await memoire.declarerCas("p", SAISIE);
  return { memoire, id };
}

describe("SurveillanceMemoire (doublure, mêmes refus que l'API)", () => {
  it("refuse la lecture d'un cas inconnu (404)", async () => {
    // Arrange
    const memoire = new SurveillanceMemoire();

    // Act & Assert
    await expect(memoire.lireCas("inconnu")).rejects.toMatchObject({ statut: 404 });
  });

  it("refuse l'écriture d'un cas inconnu (404) et d'une version périmée (409)", async () => {
    // Arrange
    const { memoire, id } = await avecUnCas();

    // Act
    const refus = await Promise.allSettled([memoire.corrigerCas("inconnu", 0, SAISIE), memoire.deciderCas(id, 5, CHOIX)]);

    // Assert
    expect(refus.map((resultat) => (resultat.status === "rejected" ? (resultat.reason as ErreurApi).statut : 0)))
      .toEqual([404, 409]);
  });

  it("enchaîne deux décisions en partant de l'état de la précédente", async () => {
    // Arrange
    const { memoire, id } = await avecUnCas();
    await memoire.deciderCas(id, 0, { etatId: "e1", motifId: "m" });

    // Act
    await memoire.deciderCas(id, 1, CHOIX);

    // Assert
    expect((await memoire.lireCas(id)).decisions.map((decision) => [decision.departId, decision.arriveeId]))
      .toEqual([["", "e1"], ["e1", "e2"]]);
  });

  it("conserve les règles tant que le catalogue des états ne change pas", async () => {
    // Arrange
    const memoire = new SurveillanceMemoire({ ...PARAMETRES_SANS_DESIGNATION, workflow: { catalogueEtatsId: "k-e",
      catalogueMotifsId: null, etatInitialId: "e1", transitions: [{ departId: "e1", arriveeId: "e2" }] } });

    // Act
    await memoire.designerCataloguesWorkflow("k-e", "k-m");

    // Assert
    expect(memoire.parametres.workflow).toEqual({ catalogueEtatsId: "k-e", catalogueMotifsId: "k-m", etatInitialId: "e1",
      transitions: [{ departId: "e1", arriveeId: "e2" }] });
  });

  it("part de l'état initial configuré pour un cas sans décision", async () => {
    // Arrange
    const { memoire, id } = await avecUnCas();
    memoire.parametres = { ...memoire.parametres, workflow: { ...memoire.parametres.workflow, etatInitialId: "e1" } };

    // Act
    await memoire.deciderCas(id, 0, CHOIX);

    // Assert
    expect((await memoire.lireCas(id)).decisions[0]?.departId).toBe("e1");
  });
});
