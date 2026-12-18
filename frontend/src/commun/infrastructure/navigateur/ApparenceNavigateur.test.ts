import { beforeEach, describe, expect, it, vi } from "vitest";
import { MediaFactice } from "../../../test/MediaFactice";
import { ApparenceNavigateur, CLE_THEME } from "./ApparenceNavigateur";

describe("ApparenceNavigateur", () => {
  beforeEach(() => { localStorage.clear(); });

  it("applique dès sa construction le thème gardé sur le poste, avant le premier rendu (ST-78, règle 4)", () => {
    // Arrange
    localStorage.setItem(CLE_THEME, "sombre");
    const racine = document.createElement("html");

    // Act
    new ApparenceNavigateur(localStorage, racine, undefined);

    // Assert
    expect(racine.dataset["theme"]).toBe("sombre");
  });

  it("laisse jouer l'appareil quand la valeur gardée est inconnue", () => {
    // Arrange
    localStorage.setItem(CLE_THEME, "bleu");
    const racine = document.createElement("html");

    // Act
    new ApparenceNavigateur(localStorage, racine, undefined);

    // Assert
    expect(racine.dataset["theme"]).toBeUndefined();
  });

  it("garde un thème imposé et le pose sur la racine du document", () => {
    // Arrange
    const racine = document.createElement("html");
    const apparence = new ApparenceNavigateur(localStorage, racine, undefined);

    // Act
    apparence.choisir("clair");

    // Assert
    expect(localStorage.getItem(CLE_THEME)).toBe("clair");
    expect(racine.dataset["theme"]).toBe("clair");
  });

  it("efface la clé et l'attribut quand l'utilisateur revient à l'appareil", () => {
    // Arrange
    const racine = document.createElement("html");
    const apparence = new ApparenceNavigateur(localStorage, racine, undefined);
    apparence.choisir("sombre");

    // Act
    apparence.choisir("appareil");

    // Assert
    expect(localStorage.getItem(CLE_THEME)).toBeNull();
    expect(racine.dataset["theme"]).toBeUndefined();
  });

  it("lit le réglage sombre de l'appareil", () => {
    // Arrange
    const apparence = new ApparenceNavigateur(localStorage, document.createElement("html"), new MediaFactice(true).requete());

    // Act
    const sombre = apparence.estAppareilSombre();

    // Assert
    expect(sombre).toBe(true);
  });

  it("tient l'appareil pour clair quand le navigateur n'expose pas matchMedia", () => {
    // Arrange
    const apparence = new ApparenceNavigateur(localStorage, document.createElement("html"), undefined);

    // Act
    const sombre = apparence.estAppareilSombre();

    // Assert
    expect(sombre).toBe(false);
  });

  it("prévient l'abonné quand l'appareil change de mode, la nuit venue (ST-78, règle 6)", () => {
    // Arrange
    const media = new MediaFactice(false);
    const apparence = new ApparenceNavigateur(localStorage, document.createElement("html"), media.requete());
    const ecouteur = vi.fn();
    apparence.abonner(ecouteur);

    // Act
    media.changer(true);

    // Assert
    expect(ecouteur).toHaveBeenCalledOnce();
    expect(apparence.estAppareilSombre()).toBe(true);
  });

  it("cesse d'écouter l'appareil après le désabonnement", () => {
    // Arrange
    const media = new MediaFactice(false);
    const apparence = new ApparenceNavigateur(localStorage, document.createElement("html"), media.requete());
    const ecouteur = vi.fn();
    apparence.abonner(ecouteur)();

    // Act
    media.changer(true);

    // Assert
    expect(ecouteur).not.toHaveBeenCalled();
  });
});
