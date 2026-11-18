import { describe, expect, it, vi } from "vitest";
import { SessionFactice } from "../../test/SessionFactice";
import { creerDependances } from "./creerDependances";

describe("creerDependances", () => {
  it("branche les ports sur l'API par le transport fourni", async () => {
    // Arrange
    const transport = vi.fn<typeof fetch>().mockResolvedValue(new Response("[]", { status: 200 }));
    const dependances = creerDependances(new SessionFactice({ jeton: "j", locataire: "t", portee: "locataire", permissionsPlateforme: [] }), () => "fr-CA",
      transport);

    // Act
    const types = await dependances.typesIdentifiant.lister();

    // Assert
    expect(types).toEqual([]);
    expect(transport).toHaveBeenCalledWith("/api/v1/referentiels/types-identifiant", expect.anything());
    expect(dependances.patients).toBeDefined();
    expect(dependances.organisation).toBeDefined();
    expect(dependances.catalogues).toBeDefined();
    expect(dependances.acces).toBeDefined();
    expect(dependances.connexion).toBeDefined();
    expect(dependances.integration).toBeDefined();
    expect(dependances.laboratoire).toBeDefined();
    expect(dependances.parcours).toBeDefined();
    expect(dependances.precaution).toBeDefined();
    expect(dependances.surveillance).toBeDefined();
    expect(dependances.alerte).toBeDefined();
    expect(dependances.eclosion).toBeDefined();
    expect(dependances.exposition).toBeDefined();
    expect(dependances.analytique).toBeDefined();
    expect(dependances.audit).toBeDefined();
    expect(dependances.configuration).toBeDefined();
    expect(dependances.evenement).toBeDefined();
  });
});
