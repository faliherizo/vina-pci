import { describe, expect, it, vi } from "vitest";
import type { Apparence } from "../commun/application/port/Apparence";

/** Contrat observable du port Apparence (LSP) : exécuté contre la doublure et contre l'adaptateur du navigateur, appareil en clair. */
export function contratApparence(nom: string, fabrique: () => Apparence): void {
  describe(`contrat Apparence — ${nom}`, () => {
    it("suit l'appareil tant que rien n'est choisi (ST-78, règle 1)", () => {
      // Arrange
      const apparence = fabrique();

      // Act
      const preference = apparence.preference();

      // Assert
      expect(preference).toBe("appareil");
      expect(apparence.estAppareilSombre()).toBe(false);
    });

    it("retient la préférence choisie", () => {
      // Arrange
      const apparence = fabrique();

      // Act
      apparence.choisir("sombre");

      // Assert
      expect(apparence.preference()).toBe("sombre");
    });

    it("revient à l'appareil quand on le choisit de nouveau", () => {
      // Arrange
      const apparence = fabrique();
      apparence.choisir("clair");

      // Act
      apparence.choisir("appareil");

      // Assert
      expect(apparence.preference()).toBe("appareil");
    });

    it("prévient chaque abonné d'un choix", () => {
      // Arrange
      const apparence = fabrique();
      const ecouteur = vi.fn();
      apparence.abonner(ecouteur);

      // Act
      apparence.choisir("clair");

      // Assert
      expect(ecouteur).toHaveBeenCalledOnce();
    });

    it("ne prévient plus un abonné désabonné", () => {
      // Arrange
      const apparence = fabrique();
      const ecouteur = vi.fn();
      const desabonner = apparence.abonner(ecouteur);
      desabonner();

      // Act
      apparence.choisir("sombre");

      // Assert
      expect(ecouteur).not.toHaveBeenCalled();
    });
  });
}
