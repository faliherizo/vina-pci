import { describe, expect, it } from "vitest";
import { versDemandeDeclaration, versDemandeDesignation, versDemandeLevee, versParametres, versPrecaution } from "./mappeurPrecaution";

const ACTIVE = { id: "p", patientId: "d", installationId: "i", typeId: "t", motifId: "m", debut: "2026-11-02T09:00:00" };

describe("mappeurPrecaution", () => {
  it.each([[{}], [{ fin: null, motifLeveeId: null }], [{ fin: "2026-11-05T10:00:00" }], [{ motifLeveeId: "l" }]])(
    "considère active une précaution sans fin ni motif de levée complets (%j)", (levee: object) => {
      // Act
      const precaution = versPrecaution({ ...ACTIVE, ...levee });

      // Assert
      expect(precaution.levee).toBeNull();
    });

  it("lit la levée d'une précaution levée", () => {
    // Act
    const precaution = versPrecaution({ ...ACTIVE, fin: "2026-11-05T10:00:00", motifLeveeId: "l" });

    // Assert
    expect(precaution.levee).toEqual({ fin: "2026-11-05T10:00:00", motifLeveeId: "l" });
  });

  it("omet les champs vides et complète les moments saisis à la minute", () => {
    // Act
    const demande = versDemandeDeclaration({ installationId: "i", typeId: "", motifId: "m", debut: "2026-11-02T09:00" });

    // Assert
    expect(demande).toEqual({ installationId: "i", typeId: undefined, motifId: "m", debut: "2026-11-02T09:00:00" });
    expect(versDemandeLevee({ fin: "", motifLevee: "" })).toEqual({ fin: undefined, motifLevee: undefined });
  });

  it("omet les catalogues non désignés", () => {
    // Act
    const demande = versDemandeDesignation({ catalogueTypesId: "k-t", catalogueMotifsId: null, catalogueMotifsLeveeId: null });

    // Assert
    expect(demande).toEqual({ catalogueTypesId: "k-t" });
  });

  it("lit l'absence de désignation comme null", () => {
    // Act
    const parametres = versParametres({ catalogues: [], types: [], motifs: [], motifsLevee: [] });

    // Assert
    expect(parametres).toMatchObject({ catalogueTypesId: null, catalogueMotifsId: null, catalogueMotifsLeveeId: null });
  });
});
