import { describe, expect, it, vi } from "vitest";
import { MediaFactice } from "../../test/MediaFactice";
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
    expect(dependances.mortalite).toBeDefined();
    expect(dependances.apparence.preference()).toBe("appareil");
  });

  it("sert le fournisseur d'identité sous /oidc de la même origine, royaume et client par défaut (ST-14)", async () => {
    // Arrange
    const reponses = vi.fn<typeof fetch>().mockImplementation(() => Promise.resolve(new Response(JSON.stringify({
      authorization_endpoint: "http://localhost:3000/oidc/realms/pci-demo/auth", token_endpoint: "t" }), { status: 200 })));
    vi.stubGlobal("fetch", reponses);
    const dependances = creerDependances(new SessionFactice({ jeton: "j", locataire: "t", portee: "locataire", permissionsPlateforme: [] }),
      () => "fr-CA");

    // Act
    const adresse = new URL(await dependances.fournisseurIdentite.adresseConnexion("/"));

    // Assert
    expect(reponses.mock.calls[0]?.[0]).toBe(`${window.location.origin}/oidc/realms/pci-demo/.well-known/openid-configuration`);
    expect(adresse.searchParams.get("client_id")).toBe("pci-web");
    expect(adresse.searchParams.get("code_challenge")).toMatch(/^[A-Za-z0-9_-]{43}$/);
    vi.unstubAllGlobals();
  });

  it("prend le royaume et le client de la construction du client (ST-14)", async () => {
    // Arrange
    vi.stubEnv("VITE_OIDC_ROYAUME", "sqo");
    vi.stubEnv("VITE_OIDC_CLIENT", "pci-sqo");
    const reponses = vi.fn<typeof fetch>().mockImplementation(() => Promise.resolve(new Response(JSON.stringify({
      authorization_endpoint: "http://localhost:3000/oidc/realms/sqo/auth", token_endpoint: "t" }), { status: 200 })));
    vi.stubGlobal("fetch", reponses);
    const dependances = creerDependances(new SessionFactice({ jeton: "j", locataire: "t", portee: "locataire", permissionsPlateforme: [] }),
      () => "fr-CA");

    // Act
    const adresse = new URL(await dependances.fournisseurIdentite.adresseConnexion("/"));

    // Assert
    expect(reponses.mock.calls[0]?.[0]).toEqual(expect.stringContaining("/oidc/realms/sqo/"));
    expect(adresse.searchParams.get("client_id")).toBe("pci-sqo");
    vi.unstubAllGlobals();
    vi.unstubAllEnvs();
  });

  it("lit le mode sombre de l'appareil quand le navigateur expose matchMedia (ST-78)", () => {
    // Arrange
    const requete = vi.fn(new MediaFactice(true).requete());
    vi.stubGlobal("matchMedia", requete);

    // Act
    const dependances = creerDependances(new SessionFactice({ jeton: "j", locataire: "t", portee: "locataire", permissionsPlateforme: [] }),
      () => "fr-CA");

    // Assert
    expect(dependances.apparence.estAppareilSombre()).toBe(true);
    expect(requete).toHaveBeenCalledWith("(prefers-color-scheme: dark)");
    vi.unstubAllGlobals();
  });
});
