import { describe, expect, it, vi } from "vitest";
import { CaptureEcranNavigateur, estCapturable } from "./CaptureEcranNavigateur";

describe("CaptureEcranNavigateur (ST-68, ADR 0060)", () => {
  it("capture le corps du document en PNG et retire le préfixe data:", async () => {
    // Arrange
    const rendre = vi.fn<(noeud: HTMLElement) => Promise<string>>(() => Promise.resolve("data:image/png;base64,iVBORw0KGgo="));
    const capture = new CaptureEcranNavigateur(document, rendre);

    // Act
    const prise = await capture.capturer();

    // Assert
    expect(prise).toEqual({ base64: "iVBORw0KGgo=", type: "image/png" });
    expect(rendre.mock.calls[0]?.[0]).toBe(document.body);
  });

  it.each([["input", false], ["textarea", false], ["select", false], ["dialog", false], ["div", true], ["img", true]])(
    "exclut de la capture un élément %s : %s", (balise, attendu) => {
      // Act
      const retenu = estCapturable(document.createElement(balise));

      // Assert
      expect(retenu).toBe(attendu);
    });

  it("garde les nœuds de texte", () => {
    // Act
    const retenu = estCapturable(document.createTextNode("Patients"));

    // Assert
    expect(retenu).toBe(true);
  });

  it("transmet le filtre des champs de saisie à html-to-image", async () => {
    // Arrange
    let options: unknown;
    const capture = new CaptureEcranNavigateur(document, (_noeud, choix) => { options = choix; return Promise.resolve("data:,x"); });

    // Act
    await capture.capturer();

    // Assert
    expect(options).toMatchObject({ filter: estCapturable, pixelRatio: 1 });
  });
});
