import { describe, expect, it } from "vitest";
import { agentsSaisis, depuisParDefaut, filtreAgents } from "./porteeReprise";

describe("porteeReprise", () => {
  it("propose de reprendre depuis le même jour deux ans plus tôt (ST-52, CA-7)", () => {
    // Act
    const depuis = depuisParDefaut(new Date(2026, 11, 7));

    // Assert
    expect(depuis).toBe("2024-12-07");
  });

  it("découpe les codes d'agent saisis sans blancs ni codes vides (ST-52, CA-4)", () => {
    // Act
    const agents = agentsSaisis(" SARM, erv ;; ,BGNPC ");

    // Assert
    expect(agents).toEqual(["SARM", "erv", "BGNPC"]);
  });

  it("ne rend aucun code pour une saisie vide : tous les agents sont repris (ST-52, CA-4)", () => {
    // Act
    const agents = agentsSaisis("   ");

    // Assert
    expect(agents).toEqual([]);
  });

  it("ne filtre les agents que pour les portages (ST-52)", () => {
    // Act
    const natures = (["PORTAGE", "PRECAUTION", "CAS", "ECLOSION"] as const).map(filtreAgents);

    // Assert
    expect(natures).toEqual([true, false, false, false]);
  });
});
