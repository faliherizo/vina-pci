import { describe, expect, it } from "vitest";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { PatientGateway } from "../patient/application/port/PatientGateway";

export const FICHE_TREMBLAY = {
  id: "p-1", nom: "Tremblay", prenom: "Jeanne", dateNaissance: "1985-04-12", etatIdentite: "PROVISOIRE" as const,
  identifiants: [{ id: "i-1", typeIdentifiantId: "t-nas", valeurMasquee: "••••••286" }], sexeId: null,
};

export const FUSION_TREMBLAY = {
  id: "f-1", survivantId: "p-1", absorbeId: "p-2", origine: "ADT A40 M1", appliqueeLe: "2026-11-02T13:31:00Z", active: true, defusion: null,
};
export const MOTIF_DEFUSION = "Fusion erronée signalée par les archives";

/** Contrat observable du port (LSP, normes §2) : exécuté contre la doublure et contre l'adaptateur HTTP. */
export function contratPatientGateway(nom: string, fabrique: () => PatientGateway): void {
  describe(`contrat PatientGateway — ${nom}`, () => {
    it("trouve un patient par son nom complet, sans égard aux accents ni à la casse (ADR 0040)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const page = await gateway.rechercher({ nom: "trémblay", dateNaissance: "", page: 1 });

      // Assert
      expect(page.elements.map((patient) => patient.id)).toEqual(["p-1"]);
    });

    it("ne trouve pas un patient par un fragment de son nom (ADR 0040)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const page = await gateway.rechercher({ nom: "Tre", dateNaissance: "", page: 1 });

      // Assert
      expect(page.elements).toEqual([]);
    });

    it("trouve un patient par la valeur exacte de son identifiant, sans espaces de bord (EF-025)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const page = await gateway.rechercherParIdentifiant({ codeType: "NAS", valeur: " 046454286 " }, 1);

      // Assert
      expect(page.elements.map((patient) => patient.id)).toEqual(["p-1"]);
    });

    it("ne trouve personne pour une valeur voisine (EF-025)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const page = await gateway.rechercherParIdentifiant({ codeType: "NAS", valeur: "046454287" }, 1);

      // Assert
      expect(page.elements).toEqual([]);
    });

    it("propose à la recherche les seuls types actifs (EF-025)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const types = await gateway.typesRecherchables();

      // Assert
      expect(types).toEqual([{ code: "NAS", libelles: { "fr-CA": "NAS" } }]);
    });

    it("rend la fiche avec ses identifiants masqués seulement", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const fiche = await gateway.consulter("p-1");

      // Assert
      expect(fiche.identifiants).toEqual(FICHE_TREMBLAY.identifiants);
    });

    it("rejette une fiche inconnue par une ErreurApi 404", async () => {
      // Arrange
      const gateway = fabrique();

      // Act & Assert
      await expect(gateway.consulter("inconnu")).rejects.toMatchObject({ statut: 404, code: "patient.introuvable" });
    });

    it("rend la valeur en clair d'un démasquage motivé", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const valeur = await gateway.demasquer("p-1", "i-1", "Déclaration SI-SPIN");

      // Assert
      expect(valeur).toBe("046454286");
    });

    it("rejette un démasquage sans motif", async () => {
      // Arrange
      const gateway = fabrique();

      // Act & Assert
      await expect(gateway.demasquer("p-1", "i-1", " ")).rejects.toBeInstanceOf(ErreurApi);
    });

    it("rend des paramètres sans catalogue des sexes désigné (ST-13 bis)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const parametres = await gateway.lireParametres();

      // Assert
      expect(parametres).toEqual({ catalogueSexesId: null, catalogues: [], sexes: [] });
    });

    it("accepte le retrait de la désignation", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const retrait = gateway.designer(null);

      // Assert
      await expect(retrait).resolves.toBeUndefined();
    });

    it("rend les libellés des types du tenant", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const types = await gateway.libellesTypes();

      // Assert
      expect(types).toEqual([{ id: "t-nas", libelles: { "fr-CA": "NAS" } }]);
    });

    it("liste les fusions du patient (ST-38)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const fusions = await gateway.fusions("p-1");

      // Assert
      expect(fusions).toEqual([FUSION_TREMBLAY]);
    });

    it("défait une fusion active avec un motif (ST-38)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const defusion = gateway.defusionner("p-1", "f-1", MOTIF_DEFUSION);

      // Assert
      await expect(defusion).resolves.toBeUndefined();
    });

    it("refuse une défusion au motif trop court, sur le champ motif (ST-38)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const defusion = gateway.defusionner("p-1", "f-1", "bref");

      // Assert
      await expect(defusion).rejects.toMatchObject({ statut: 400, erreurs: [{ champ: "motif", code: "patient.fusion.motif-invalide" }] });
    });

    it("tait une fusion inconnue (ST-38)", async () => {
      // Arrange
      const gateway = fabrique();

      // Act
      const defusion = gateway.defusionner("p-1", "inconnue", MOTIF_DEFUSION);

      // Assert
      await expect(defusion).rejects.toMatchObject({ statut: 404, code: "patient.fusion.introuvable" });
    });
  });
}
