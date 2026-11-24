import { describe, expect, it } from "vitest";
import type { Courbe } from "../modele/Analytique";
import { comparerCourbes } from "./comparerCourbes";

function courbe(programmeId: string, points: Courbe["points"]): Courbe {
  return { programmeId, granularite: "SEMAINE", points, ventilation: [] };
}

describe("comparerCourbes", () => {
  it("aligne les deux courbes pas par pas, dans l'ordre chronologique, un pas absent comptant 0 cas", () => {
    // Arrange
    const sarm = courbe("p-sarm", [{ debut: "2026-03-08", cas: 2 }, { debut: "2026-03-01", cas: 1 }]);
    const erv = courbe("p-erv", [{ debut: "2026-03-01", cas: 4 }, { debut: "2026-03-15", cas: 1 }]);

    // Act
    const points = comparerCourbes(sarm, erv);

    // Assert
    expect(points).toEqual([
      { debut: "2026-03-01", cas: 1, casCompares: 4 },
      { debut: "2026-03-08", cas: 2, casCompares: 0 },
      { debut: "2026-03-15", cas: 0, casCompares: 1 },
    ]);
  });
});
