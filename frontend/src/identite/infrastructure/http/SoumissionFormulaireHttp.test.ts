import { afterEach, describe, expect, it, vi } from "vitest";
import { soumissionFormulaire } from "./SoumissionFormulaireHttp";

describe("soumissionFormulaire", () => {
  afterEach(() => { vi.restoreAllMocks(); document.body.replaceChildren(); });

  it("envoie les champs en POST par un formulaire caché, sans rien mettre dans l'adresse", () => {
    // Arrange
    const envoi = vi.spyOn(HTMLFormElement.prototype, "submit").mockImplementation(() => undefined);
    const soumettre = soumissionFormulaire(document);

    // Act
    soumettre("https://pci.exemple.ca/oidc/realms/pci-demo/protocol/openid-connect/logout", { client_id: "pci-web", id_token_hint: "e.c.s" });

    // Assert
    const formulaire = document.querySelector("form");
    expect(envoi).toHaveBeenCalledTimes(1);
    expect(formulaire?.method).toBe("post");
    expect(formulaire?.action).toBe("https://pci.exemple.ca/oidc/realms/pci-demo/protocol/openid-connect/logout");
    expect(formulaire?.hidden).toBe(true);
    expect(Object.fromEntries(new FormData(formulaire ?? undefined))).toEqual({ client_id: "pci-web", id_token_hint: "e.c.s" });
  });
});
