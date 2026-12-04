import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { AnalytiqueGatewayHttp } from "./AnalytiqueGatewayHttp";

const COMPARAISON = "/api/v1/analytique/courbe/comparaison";
const POINTS = [{ debut: "2026-03-01", cas: 1 }];

function gateway() {
  const http = new ClientHttpFactice({
    [`${COMPARAISON}?programmeId=p&mode=INSTALLATIONS&debut=2026-03-01&fin=2026-03-07&granularite=SEMAINE&installationId=h&installationId=g`]:
      () => ({ programmeId: "p", mode: "INSTALLATIONS", granularite: "SEMAINE", series: [
        { installationId: "h", debut: "2026-03-01", fin: "2026-03-07", points: POINTS },
        { installationId: "g", debut: "2026-03-01", fin: "2026-03-07", points: POINTS }] }),
    [`${COMPARAISON}?programmeId=p&mode=ANNEE_PRECEDENTE&debut=2026-03-01`]: () => ({ programmeId: "p", mode: "ANNEE_PRECEDENTE",
      granularite: "JOUR", series: [{ debut: "2026-03-01", fin: "2026-03-01", points: POINTS },
        { installationId: null, debut: "2025-03-01", fin: "2025-03-01", points: POINTS }] }),
  });
  return new AnalytiqueGatewayHttp(http);
}

describe("AnalytiqueGatewayHttp — comparaison de courbes (ST-35)", () => {
  it("répète le paramètre installationId pour chaque installation comparée", async () => {
    // Arrange
    const analytique = gateway();

    // Act
    const comparaison = await analytique.comparerCourbes({ programmeId: "p", mode: "INSTALLATIONS", installations: ["h", "g"],
      debut: "2026-03-01", fin: "2026-03-07", granularite: "SEMAINE" });

    // Assert
    expect(comparaison.series.map((serie) => serie.installationId)).toEqual(["h", "g"]);
    expect(comparaison.granularite).toBe("SEMAINE");
  });

  it("omet les champs vides et lit une installation absente comme toute la portée", async () => {
    // Arrange
    const analytique = gateway();

    // Act
    const comparaison = await analytique.comparerCourbes({ programmeId: "p", mode: "ANNEE_PRECEDENTE", installations: [],
      debut: "2026-03-01", fin: "", granularite: "" });

    // Assert
    expect(comparaison.mode).toBe("ANNEE_PRECEDENTE");
    expect(comparaison.series.map((serie) => [serie.installationId, serie.debut])).toEqual([[null, "2026-03-01"], [null, "2025-03-01"]]);
  });
});
