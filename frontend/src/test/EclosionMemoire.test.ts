import { describe, expect, it } from "vitest";
import { EclosionMemoire } from "./EclosionMemoire";

const NOUVELLE = { numero: "ECL-1", categorieId: "c", agentId: "", debut: "2026-03-01", lieux: ["i"], mesures: [] };

describe("EclosionMemoire (doublure, mêmes refus que l'API)", () => {
  it("refuse un numéro déjà utilisé (409)", async () => {
    // Arrange
    const memoire = new EclosionMemoire();
    await memoire.ouvrir(NOUVELLE);

    // Act & Assert
    await expect(memoire.ouvrir(NOUVELLE)).rejects.toMatchObject({ statut: 409 });
  });

  it("refuse d'écrire sur une éclosion inconnue (404)", async () => {
    // Act & Assert
    await expect(memoire().rattacher("e-x", { casId: "k", justification: "Lien" })).rejects.toMatchObject({ statut: 404 });
  });

  it("n'ajuste que l'éclosion visée et garde un cas inconnu sans date", async () => {
    // Arrange
    const doublure = memoire();
    await doublure.ouvrir(NOUVELLE);
    await doublure.ouvrir({ ...NOUVELLE, numero: "ECL-2", agentId: "a" });

    // Act
    await doublure.rattacher("e-1", { casId: "k-inconnu", justification: "Lien" });

    // Assert
    expect(doublure.fiches.map((fiche) => fiche.cas.length)).toEqual([1, 0]);
    expect(doublure.fiches[0]?.cas[0]?.debut).toBeNull();
    expect(doublure.fiches[1]?.eclosion.agentId).toBe("a");
  });

  it("refuse une fin vide (400)", async () => {
    // Act & Assert
    await expect(memoire().cloturer("e-x", "")).rejects.toMatchObject({ statut: 400 });
  });

  it("refuse la clôture d'une éclosion inconnue (404)", async () => {
    // Act & Assert
    await expect(memoire().cloturer("e-x", "2026-03-10")).rejects.toMatchObject({ statut: 404 });
  });
});

function memoire(): EclosionMemoire {
  return new EclosionMemoire();
}
