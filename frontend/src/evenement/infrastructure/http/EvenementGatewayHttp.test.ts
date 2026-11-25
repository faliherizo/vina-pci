import { describe, expect, it } from "vitest";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { EvenementGatewayHttp } from "./EvenementGatewayHttp";

function gateway() {
  const http = new ClientHttpFactice({
    "/api/v1/evenements/formulaires": () => [{ id: "f", code: "iso", libelles: {}, version: 1, champs: [] }],
    "/api/v1/patients/p%2F1/evenements?page=2&taille=10": () => ({ elements: [], page: 2, totalPages: 2 }),
    "/api/v1/patients/p%2F1/evenements": () => ({ id: "ev-1" }),
    "/api/v1/evenements/rapport?formulaireId=f&champ=issue&installationId=i&page=2&taille=10": () => ({ total: 1, page: 2, totalPages: 2,
      repartition: [{ valeur: "v", nombre: 1 }, { nombre: 0 }],
      elements: [{ evenement: "e", patientId: "p", installationId: "i", moment: "2026-11-10T08:00:00" }] }),
    "/api/v1/evenements/alertes": (corps) => (corps === undefined ? { formulaires: [{ id: "f", code: "dacd", libelles: {}, designe: true }] } : undefined),
    "/api/v1/installations": () => [{ id: "i", code: "HULL", nom: "Hull", estActive: true }, { id: "x", code: "X", nom: "X", estActive: false }],
  });
  return { http, evenements: new EvenementGatewayHttp(http) };
}

describe("EvenementGatewayHttp", () => {
  it("lit les formulaires, les événements et les installations actives", async () => {
    // Arrange
    const { evenements } = gateway();

    // Act
    const [formulaires, page, installations] = await Promise.all([evenements.listerFormulaires(), evenements.listerEvenements("p/1", 2),
      evenements.listerInstallations()]);

    // Assert
    expect(formulaires).toHaveLength(1);
    expect(page.page).toBe(2);
    expect(installations).toEqual([{ id: "i", code: "HULL", nom: "Hull" }]);
  });

  it("lit puis remplace les formulaires d'alerte (ST-23)", async () => {
    // Arrange
    const { http, evenements } = gateway();
    const lus = await evenements.lireAlertes();

    // Act
    await evenements.designerAlertes(["f"]);

    // Assert
    expect(lus).toEqual([{ id: "f", code: "dacd", libelles: {}, designe: true }]);
    expect(http.appels.at(-1)).toEqual({ chemin: "/api/v1/evenements/alertes", corps: { formulaires: ["f"] } });
  });

  it("saisit un événement sans champ vide", async () => {
    // Arrange
    const { http, evenements } = gateway();

    // Act
    const resultats = await Promise.all([evenements.saisir("p/1", { formulaireId: "f", installationId: "i", moment: "2026-11-10T08:00",
      valeurs: { site: "v", note: " " } }), evenements.saisir("p/1", { formulaireId: "", installationId: "", moment: "", valeurs: {} })]);

    // Assert
    expect(resultats[0]).toBe("ev-1");
    expect(http.appels.map((appel) => appel.corps)).toEqual([{ formulaireId: "f", installationId: "i", moment: "2026-11-10T08:00", valeurs: { site: "v" } },
      { valeurs: {} }]);
  });

  it("produit le rapport sans critère vide et rend null une valeur absente (ST-19)", async () => {
    // Arrange
    const { evenements } = gateway();

    // Act
    const rapport = await evenements.rapporter({ formulaireId: "f", champ: "issue", installationId: "i", debut: "", fin: "", page: 2 });

    // Assert
    expect(rapport).toEqual({ total: 1, page: 2, totalPages: 2, repartition: [{ valeur: "v", nombre: 1 }, { valeur: null, nombre: 0 }],
      elements: [{ evenement: "e", patientId: "p", installationId: "i", moment: "2026-11-10T08:00:00", valeur: null }] });
  });
});
