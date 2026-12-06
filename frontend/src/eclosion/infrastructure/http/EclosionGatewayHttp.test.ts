import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { EclosionGatewayHttp } from "./EclosionGatewayHttp";

const OUVERTE = { id: "e/1", numero: "ECL-1", categorieId: "c", debut: "2026-03-01", lieux: ["i"], nombreCas: 1 };
const CLOTUREE = { ...OUVERTE, id: "e-2", agentId: "a", fin: "2026-03-10" };
const CAS_LISIBLE = { casId: "k-1", patientId: "p", installationId: "i", debut: "2026-03-02", justification: "Index",
  rattachePar: "moi", rattacheLe: "2026-03-02T10:00:00Z" };
const CAS_ILLISIBLE = { casId: "k-2", justification: "Perdu", rattachePar: "moi", rattacheLe: "2026-03-03T10:00:00Z" };
const DETAIL = { eclosion: OUVERTE, ouvertePar: "moi", ouverteLe: "2026-03-01T10:00:00Z", mesures: ["m"],
  cas: [CAS_LISIBLE, CAS_ILLISIBLE], courbe: [{ jour: "2026-03-02", nombre: 1 }] };

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/eclosions?ouvertes=true&page=2&taille=10": () => ({ elements: [OUVERTE, CLOTUREE], page: 2, totalPages: 3 }),
    "/api/v1/eclosions/e%2F1": () => DETAIL,
    "/api/v1/eclosions/e-2": () => ({ ...DETAIL, clotureePar: "moi", clotureeLe: "2026-03-10T10:00:00Z", reprisDe: "SPI" }),
    "/api/v1/eclosions/e-3": () => ({ ...DETAIL, clotureePar: "moi" }),
    "/api/v1/eclosions": () => ({ id: "e-9" }),
    "/api/v1/eclosions/e%2F1/perimetre": () => undefined,
    "/api/v1/eclosions/e%2F1/cas": () => undefined,
    "/api/v1/eclosions/e%2F1/cloture": () => undefined,
    "/api/v1/eclosions/signaux": () => [{ programmeId: "g", seuil: 3, fenetreJours: 2, installationId: "i", cas: ["k"] }],
    "/api/v1/eclosions/parametres": () => ({ catalogues: [], categories: [], agents: [], mesures: [], programmes: [], regles: [] }),
    "/api/v1/eclosions/parametres/catalogues": () => undefined,
    "/api/v1/eclosions/parametres/signaux": () => undefined,
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
    "/api/v1/surveillance/cas?page=1&taille=10": () => ({ elements: [{ id: "k", programmeId: "g", debut: "2026-03-01" },
      { id: "k-2", programmeId: "g", installationId: "i", debut: "2026-03-02" }], page: 1, totalPages: 1 }),
  });
  return { http, eclosions: new EclosionGatewayHttp(http) };
}

describe("EclosionGatewayHttp", () => {
  it("lit le registre en distinguant les éclosions ouvertes", async () => {
    // Arrange
    const { eclosions } = gateway();

    // Act
    const page = await eclosions.listerEclosions(2, true);

    // Assert
    expect(page.elements.map((eclosion) => [eclosion.agentId, eclosion.fin])).toEqual([[null, null], ["a", "2026-03-10"]]);
    expect(page.totalPages).toBe(3);
  });

  it("lit la fiche, ses cas illisibles et sa clôture complète seulement", async () => {
    // Arrange
    const { eclosions } = gateway();

    // Act
    const fiches = await Promise.all([eclosions.lireEclosion("e/1"), eclosions.lireEclosion("e-2"), eclosions.lireEclosion("e-3")]);

    // Assert
    expect(fiches.map((fiche) => fiche.cloture)).toEqual([null, { par: "moi", le: "2026-03-10T10:00:00Z" }, null]);
    expect(fiches[0].cas[1]).toMatchObject({ patientId: null, installationId: null, debut: null });
  });

  it("lit l'origine d'une éclosion reprise, absente pour une éclosion ouverte dans la plateforme (ST-50)", async () => {
    // Arrange
    const { eclosions } = gateway();

    // Act
    const fiches = await Promise.all([eclosions.lireEclosion("e/1"), eclosions.lireEclosion("e-2")]);

    // Assert
    expect(fiches.map((fiche) => fiche.reprisDe)).toEqual([null, "SPI"]);
  });

  it("ouvre une éclosion sans transmettre les choix vides", async () => {
    // Arrange
    const { http, eclosions } = gateway();

    // Act
    const id = await eclosions.ouvrir({ numero: "ECL-1", categorieId: "c", agentId: "", debut: "2026-03-01", lieux: ["i"],
      mesures: [] });

    // Assert
    expect(id).toBe("e-9");
    expect(http.appels.at(-1)?.corps).toEqual({ numero: "ECL-1", categorieId: "c", debut: "2026-03-01", lieux: ["i"], mesures: [] });
  });

  it("ajuste, rattache et clôture", async () => {
    // Arrange
    const { http, eclosions } = gateway();

    // Act
    await Promise.all([eclosions.ajuster("e/1", { lieux: ["i"], mesures: [] }),
      eclosions.rattacher("e/1", { casId: "k", justification: "Lien" }), eclosions.cloturer("e/1", "2026-03-10"),
      eclosions.cloturer("e/1", "")]);

    // Assert
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ lieux: ["i"], mesures: [] }, { casId: "k", justification: "Lien" },
      { fin: "2026-03-10" }, {}]);
  });

  it("lit les signaux, les paramètres, les installations actives et les cas candidats", async () => {
    // Arrange
    const { eclosions } = gateway();

    // Act
    const [signaux, parametres, installations, cas] = await Promise.all([eclosions.listerSignaux(), eclosions.lireParametres(),
      eclosions.listerInstallations(), eclosions.listerCas(1)]);

    // Assert
    expect(signaux).toHaveLength(1);
    expect(parametres.catalogueProgrammesId).toBeNull();
    expect(installations.map((installation) => installation.code)).toEqual(["HULL"]);
    expect(cas.elements.map((candidat) => candidat.installationId)).toEqual([null, "i"]);
  });

  it("désigne les catalogues choisis et remplace les règles", async () => {
    // Arrange
    const { http, eclosions } = gateway();

    // Act
    await Promise.all([eclosions.designer({ catalogueCategoriesId: "c", catalogueAgentsId: null, catalogueMesuresId: null,
      catalogueProgrammesId: "p" }), eclosions.definirRegles([{ programmeId: "g", seuil: 3, fenetreJours: 2 }])]);

    // Assert
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ catalogueCategoriesId: "c", catalogueProgrammesId: "p" },
      { regles: [{ programmeId: "g", seuil: 3, fenetreJours: 2 }] }]);
  });
});
