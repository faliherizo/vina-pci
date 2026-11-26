import { describe, expect, it } from "vitest";
import type { LigneVentilee, ResultatVentile, VentilationParPeriode } from "../modele/Analytique";
import { rangeesCroisees } from "./rangeesCroisees";

function ligne(cle: string, numerateur: number): LigneVentilee {
  return { cle, code: cle, nom: null, libelles: {}, periode: null, numerateur, denominateur: 100, valeur: numerateur };
}

function ventile(lignes: readonly LigneVentilee[]): ResultatVentile {
  return { global: { indicateur: { id: "i", code: "c", libelles: {}, formule: { programmeId: "p", etats: [], denominateur: "PATIENTS_JOURS",
    typeExpositionId: null, multiplicateur: 1000 }, version: 1 }, installationId: "h", debut: "2026-04-01", fin: "2027-03-31", numerateur: 0, denominateur: 0,
  valeur: null }, axe: "SPECIALITE", lignes, nonAttribues: 0 };
}

function croisement(exercice: readonly LigneVentilee[], periodes: readonly (readonly LigneVentilee[])[]): VentilationParPeriode {
  return { exercice: ventile(exercice), periodes: periodes.map((lignes, rang) => ({ periode: { numero: rang + 1, debut: "", fin: "" },
    ventilation: ventile(lignes) })) };
}

describe("rangeesCroisees (ST-27)", () => {
  it("garde l'ordre de l'exercice et place chaque ligne sous sa période", () => {
    // Arrange
    const donnees = croisement([ligne("B", 3), ligne("A", 1)], [[ligne("A", 1)], [ligne("B", 3)]]);

    // Act
    const rangees = rangeesCroisees(donnees);

    // Assert
    expect(rangees.map((rangee) => rangee.valeur.cle)).toEqual(["B", "A"]);
    expect(rangees[0]?.periodes.map((cellule) => cellule?.numerateur ?? null)).toEqual([null, 3]);
    expect(rangees[1]?.exercice?.numerateur).toBe(1);
  });

  it("ajoute à la fin une valeur présente dans une période seulement, sans ligne d'exercice", () => {
    // Arrange
    const donnees = croisement([ligne("A", 1)], [[ligne("Z", 2)]]);

    // Act
    const rangees = rangeesCroisees(donnees);

    // Assert
    expect(rangees.map((rangee) => rangee.valeur.cle)).toEqual(["A", "Z"]);
    expect(rangees[1]?.exercice).toBeNull();
  });
});
