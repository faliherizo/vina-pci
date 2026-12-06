import { describe, expect, it } from "vitest";
import type { CasDto } from "../dto/SurveillanceDto";
import { versCas } from "./mappeurSurveillance";

const DECLARE: CasDto = { id: "c-1", patientId: "p-1", programmeId: "prog", installationId: "i-1", debut: "2025-03-14",
  signaleLe: "2026-12-05T15:00:00Z", detection: null, declarePar: "pilote-1", etatId: "e-conf", version: 0, acquisition: "INDETERMINEE" };

describe("mappeurSurveillance", () => {
  it("reconnaît un cas repris à son système source, le pilote étant son auteur (ST-49, ADR 0053)", () => {
    // Act
    const cas = versCas({ ...DECLARE, reprisDe: "SPI" });

    // Assert
    expect(cas.origine).toEqual({ nature: "reprise", systeme: "SPI", pilote: "pilote-1" });
  });

  it("garde déclaré un cas sans détection ni système source", () => {
    // Act
    const cas = versCas({ ...DECLARE, reprisDe: null });

    // Assert
    expect(cas.origine).toEqual({ nature: "declaration", auteur: "pilote-1" });
  });

  it("rend un pilote vide si l'API omet l'auteur d'un cas repris", () => {
    // Act
    const cas = versCas({ ...DECLARE, declarePar: null, reprisDe: "SPI" });

    // Assert
    expect(cas.origine).toEqual({ nature: "reprise", systeme: "SPI", pilote: "" });
  });
});
