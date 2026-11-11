import { describe, expect, it } from "vitest";
import { normaliserCodeCatalogue, normaliserCodeMajuscule } from "./normaliserCodes";

describe("normaliserCodes", () => {
  it("met un code de catalogue en minuscules sans espaces de bord", () => {
    // Act
    const code = normaliserCodeCatalogue("  Type-Precaution ");

    // Assert
    expect(code).toBe("type-precaution");
  });

  it("met un code de valeur ou de système en majuscules sans espaces de bord", () => {
    // Act
    const code = normaliserCodeMajuscule(" sil-p ");

    // Assert
    expect(code).toBe("SIL-P");
  });
});
