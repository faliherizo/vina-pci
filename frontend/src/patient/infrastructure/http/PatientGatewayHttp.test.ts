import { describe, expect, it } from "vitest";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ClientHttpFactice } from "../../../test/ClientHttpFactice";
import { contratPatientGateway, FICHE_TREMBLAY } from "../../../test/contratPatientGateway";
import { PatientGatewayHttp } from "./PatientGatewayHttp";

function serveur(): ClientHttpFactice {
  return new ClientHttpFactice({
    "/api/v1/patients/recherches": () => ({ elements: [FICHE_TREMBLAY], page: 1, taille: 20, total: 1, totalPages: 1 }),
    "/api/v1/patients/p-1": () => ({ ...FICHE_TREMBLAY, identifiants: [{ ...FICHE_TREMBLAY.identifiants[0], installationId: null }] }),
    "/api/v1/patients/inconnu": () => {
      throw new ErreurApi(404, "patient.introuvable");
    },
    "/api/v1/patients/p-1/identifiants/i-1/demasquage": (corps) => {
      if ((corps as { motif: string }).motif.trim() === "") throw new ErreurApi(400, "commun.validation.invalide");
      return { valeur: "046454286" };
    },
    "/api/v1/referentiels/types-identifiant": () => [{ id: "t-nas", code: "NAS", libelles: { "fr-CA": "NAS" }, sensibilite: "ELEVEE", estActif: true }],
  });
}

contratPatientGateway("adaptateur HTTP", () => new PatientGatewayHttp(serveur()));

describe("PatientGatewayHttp", () => {
  it("transmet les critères dans le corps et jamais dans l'URL", async () => {
    // Arrange
    const http = serveur();

    // Act
    await new PatientGatewayHttp(http).rechercher({ nom: " Tre ", dateNaissance: "1985-04-12", page: 2 });

    // Assert
    expect(http.appels).toEqual([{ chemin: "/api/v1/patients/recherches", corps: { nom: "Tre", dateNaissance: "1985-04-12", page: 2, taille: 10, tri: "nom" } }]);
  });

  it("encode les identifiants placés dans le chemin", async () => {
    // Arrange
    const http = new ClientHttpFactice({ "/api/v1/patients/a%2Fb": () => ({ ...FICHE_TREMBLAY, identifiants: [] }) });

    // Act
    const fiche = await new PatientGatewayHttp(http).consulter("a/b");

    // Assert
    expect(fiche.identifiants).toEqual([]);
  });
});
