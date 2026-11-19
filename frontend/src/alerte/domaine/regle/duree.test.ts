import { describe, expect, it } from "vitest";
import { heuresMinutes } from "./duree";

describe("heuresMinutes", () => {
  it("décompose une durée en heures et minutes", () => {
    // Act
    const duree = heuresMinutes(150);

    // Assert
    expect(duree).toEqual({ heures: 2, minutes: 30 });
  });
});
