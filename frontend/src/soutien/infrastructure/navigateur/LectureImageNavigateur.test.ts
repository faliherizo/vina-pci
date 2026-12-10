import { describe, expect, it, vi } from "vitest";
import { versAdresseDonnees } from "./LectureImageNavigateur";

describe("versAdresseDonnees (ST-68)", () => {
  it("rend l'image en adresse data: (img-src de la CSP)", async () => {
    // Arrange
    const image = new Blob([new Uint8Array([137, 80, 78, 71])], { type: "image/png" });

    // Act
    const adresse = await versAdresseDonnees(image);

    // Assert
    expect(adresse).toBe("data:image/png;base64,iVBORw==");
  });

  it("rejette une image illisible", async () => {
    // Arrange
    class LecteurEnEchec {
      onload: (() => void) | null = null;
      onerror: (() => void) | null = null;
      readAsDataURL(): void { this.onerror?.(); }
    }
    vi.stubGlobal("FileReader", LecteurEnEchec);

    // Act & Assert
    await expect(versAdresseDonnees(new Blob([]))).rejects.toMatchObject({ code: "soutien.capture-illisible" });
    vi.unstubAllGlobals();
  });
});
