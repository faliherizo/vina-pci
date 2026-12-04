import { describe, expect, it } from "vitest";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import { MortaliteMemoire } from "./MortaliteMemoire";

const DECLARATION = { installationId: "i-hull", date: "2026-10-20", cause: "Choc septique", imputabilite: "INDETERMINEE" };

describe("MortaliteMemoire (doublure, mêmes refus que l'API)", () => {
  it("refuse tous les champs manquants ensemble", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();

    // Act & Assert
    await expect(memoire.declarer("p", { installationId: "", date: "", cause: "", imputabilite: "X" })).rejects.toEqual(
      new ErreurApi(400, "commun.validation.invalide", [{ champ: "installationId", code: "mortalite.installation-requise" },
        { champ: "date", code: "mortalite.date-requise" }, { champ: "cause", code: "mortalite.cause-requise" },
        { champ: "imputabilite", code: "mortalite.imputabilite-inconnue" }]));
  });

  it("refuse un second décès actif, puis en accepte un après le retrait", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();
    const premier = await memoire.declarer("p", DECLARATION);
    await expect(memoire.declarer("p", DECLARATION)).rejects.toMatchObject({ statut: 409, code: "mortalite.deces-deja-declare" });
    await memoire.retirer("p", premier);

    // Act
    const second = await memoire.declarer("p", DECLARATION);

    // Assert
    expect(second).toBe("d-2");
    expect((await memoire.lireDeces("p"))?.id).toBe("d-2");
  });

  it("refuse le retrait d'un décès inconnu ou déjà retiré", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();
    const deces = await memoire.declarer("p", DECLARATION);
    await memoire.retirer("p", deces);

    // Act & Assert
    await expect(memoire.retirer("p", deces)).rejects.toMatchObject({ statut: 422, code: "mortalite.deces-deja-retire" });
    await expect(memoire.retirer("autre", deces)).rejects.toMatchObject({ statut: 404, code: "mortalite.deces-introuvable" });
  });

  it("refuse une période inversée sur le champ fin", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();

    // Act & Assert
    await expect(memoire.rapporter({ debut: "2026-10-31", fin: "2026-10-01", installationId: "", page: 1 }))
      .rejects.toMatchObject({ erreurs: [{ champ: "fin", code: "mortalite.rapport.periode-invalide" }] });
  });

  it("complète un décès : cause et imputabilité saisies, provenance de la cause tracée (ST-34)", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();
    const deces = await memoire.declarer("p", DECLARATION);

    // Act
    await memoire.completer("p", deces, { cause: "Pneumonie", imputabilite: "ATTRIBUABLE" });

    // Assert
    expect(await memoire.lireDeces("p")).toMatchObject({ cause: "Pneumonie", imputabilite: "ATTRIBUABLE", date: "2026-10-20",
      origine: { date: "SAISIE", cause: "SAISIE", modifiePar: "moi" } });
  });

  it("refuse le complément d'un décès inconnu ou invalide (ST-34)", async () => {
    // Arrange
    const memoire = new MortaliteMemoire();
    const deces = await memoire.declarer("p", DECLARATION);

    // Act & Assert
    await expect(memoire.completer("p", "inconnu", { cause: "x", imputabilite: "ATTRIBUABLE" })).rejects.toMatchObject({ statut: 404 });
    await expect(memoire.completer("p", deces, { cause: "", imputabilite: "X" })).rejects.toEqual(
      new ErreurApi(400, "commun.validation.invalide", [{ champ: "cause", code: "mortalite.cause-requise" },
        { champ: "imputabilite", code: "mortalite.imputabilite-inconnue" }]));
  });
});
