import { describe, expect, it } from "vitest";
import { AlerteMemoire } from "./AlerteMemoire";

describe("AlerteMemoire (doublure, mêmes refus que l'API)", () => {
  it("refuse un second accusé (422)", async () => {
    // Arrange
    const memoire = new AlerteMemoire();
    memoire.alertes = [{ id: "a", patientId: "p", agentId: "g", installationId: "i", nature: "ADMISSION", moment: "m", emiseLe: "e",
      accuse: { par: "moi", le: "l" } }];

    // Act & Assert
    await expect(memoire.accuser("a")).rejects.toMatchObject({ statut: 422 });
  });

  it("n'accuse que l'alerte visée", async () => {
    // Arrange
    const memoire = new AlerteMemoire();
    const base = { patientId: "p", agentId: "g", installationId: "i", nature: "ADMISSION", moment: "m", emiseLe: "e", accuse: null };
    memoire.alertes = [{ id: "a", ...base }, { id: "b", ...base }];

    // Act
    await memoire.accuser("a");

    // Assert
    expect(memoire.alertes.map((alerte) => alerte.accuse === null)).toEqual([false, true]);
  });

  it("ne lève que le portage visé", async () => {
    // Arrange
    const memoire = new AlerteMemoire();
    await memoire.declarerPortage("p", { agentId: "g", debut: "2026-10-01" });
    await memoire.declarerPortage("p", { agentId: "g", debut: "2026-10-02" });

    // Act
    await memoire.leverPortage("p", "po-1", { fin: "2026-10-20", motifFinId: "m" });

    // Assert
    expect(memoire.portages.map((portage) => portage.levee === null)).toEqual([false, true]);
  });
});
