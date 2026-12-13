import { describe, expect, it } from "vitest";
import type { ComparaisonCourbes, SerieCourbe } from "../modele/Analytique";
import { estEnPetitsMultiples, maximumComparaison, rangeesComparaison, SERIES_SUPERPOSABLES } from "./rangeesComparaison";

function serie(debut: string, points: SerieCourbe["points"]): SerieCourbe {
  return { installationId: null, debut, fin: debut, points };
}

function comparaison(series: readonly SerieCourbe[]): ComparaisonCourbes {
  return { programmeId: "p-sarm", mode: "ANNEE_PRECEDENTE", granularite: "SEMAINE", series };
}

describe("rangeesComparaison", () => {
  it("aligne les séries par rang, quelles que soient leurs dates, et laisse vides les cellules d'une série plus courte", () => {
    // Arrange
    const courante = serie("2026-03-01", [{ debut: "2026-03-01", cas: 1 }, { debut: "2026-03-08", cas: 4 }]);
    const precedente = serie("2025-03-01", [{ debut: "2025-03-01", cas: 2 }]);

    // Act
    const rangees = rangeesComparaison(comparaison([courante, precedente]));

    // Assert
    expect(rangees).toEqual([
      { debuts: ["2026-03-01", "2025-03-01"], cas: [1, 2] },
      { debuts: ["2026-03-08", null], cas: [4, null] },
    ]);
  });

  it("ne rend aucune rangée sans série", () => {
    // Act
    const rangees = rangeesComparaison(comparaison([]));

    // Assert
    expect(rangees).toEqual([]);
  });
});

describe("maximumComparaison", () => {
  it("retient le plus grand pas de toutes les séries, 0 sans cas", () => {
    // Arrange
    const series = [serie("a", [{ debut: "a", cas: 3 }]), serie("b", [{ debut: "b", cas: 7 }, { debut: "c", cas: 0 }])];

    // Act
    const maximums = [maximumComparaison(comparaison(series)), maximumComparaison(comparaison([]))];

    // Assert
    expect(maximums).toEqual([7, 0]);
  });
});

describe("estEnPetitsMultiples", () => {
  it.each([[SERIES_SUPERPOSABLES, false], [SERIES_SUPERPOSABLES + 1, true]])("%i séries : petits multiples = %s (ST-72)", (nombre, attendu) => {
    // Arrange
    const series = Array.from({ length: nombre }, (_, rang) => serie(`2026-03-0${String(rang)}`, []));

    // Act
    const resultat = estEnPetitsMultiples(comparaison(series));

    // Assert
    expect(resultat).toBe(attendu);
  });
});
