import { describe, it } from "node:test";
import assert from "node:assert/strict";
import { LivraisonRefusee, palierMaximal, planDeLivraison, version } from "./paliers.mjs";

const COMMIT = "0123456789abcdef0123456789abcdef01234567";

describe("palierMaximal", () => {
  it("borne develop à dev, main à preprod et une étiquette de version à prod", () => {
    // Arrange
    const references = ["refs/heads/develop", "refs/heads/main", "refs/tags/v1.2.3"];

    // Act
    const maximums = references.map(palierMaximal);

    // Assert
    assert.deepEqual(maximums, ["dev", "preprod", "prod"]);
  });

  for (const reference of ["refs/heads/story/st-63", "refs/tags/v1.2", "refs/tags/1.2.3"]) {
    it(`refuse la référence ${reference}`, () => {
      // Act & Assert
      assert.throws(() => palierMaximal(reference), LivraisonRefusee);
    });
  }
});

describe("version", () => {
  it("prend la version de l'étiquette", () => {
    // Act
    const resultat = version("refs/tags/v2.0.11", COMMIT);

    // Assert
    assert.equal(resultat, "2.0.11");
  });

  it("forme branche et commit court pour une branche, caractères hors norme remplacés", () => {
    // Act
    const resultat = version("refs/heads/story/st_63", COMMIT);

    // Assert
    assert.equal(resultat, "story-st-63-0123456");
  });

  it("refuse un commit qui n'est pas une empreinte complète", () => {
    // Act & Assert
    assert.throws(() => version("refs/heads/develop", "0123abc"), /Commit invalide/u);
  });

  it("refuse une référence qui n'est ni branche ni étiquette", () => {
    // Act & Assert
    assert.throws(() => version("refs/pull/12/merge", COMMIT), /Référence non livrable/u);
  });
});

describe("planDeLivraison", () => {
  it("une poussée sur develop ne déploie que dev", () => {
    // Act
    const plan = planDeLivraison({ evenement: "poussee", reference: "refs/heads/develop", commit: COMMIT });

    // Assert
    assert.deepEqual(plan.paliers, { dev: true, preprod: false, prod: false });
    assert.deepEqual(plan.reportes, []);
    assert.equal(plan.version, "develop-0123456");
  });

  it("une étiquette, Azure inactif, déploie dev et reporte preprod et prod sans échec", () => {
    // Act
    const plan = planDeLivraison({ evenement: "poussee", reference: "refs/tags/v1.0.0", commit: COMMIT });

    // Assert
    assert.deepEqual(plan.paliers, { dev: true, preprod: false, prod: false });
    assert.deepEqual(plan.reportes, ["preprod", "prod"]);
  });

  it("une étiquette, Azure actif, déploie les trois paliers", () => {
    // Act
    const plan = planDeLivraison({ evenement: "poussee", reference: "refs/tags/v1.0.0", commit: COMMIT, azureActif: true });

    // Assert
    assert.deepEqual(plan.paliers, { dev: true, preprod: true, prod: true });
    assert.deepEqual(plan.reportes, []);
  });

  it("une poussée sur main va jusqu'à preprod", () => {
    // Act
    const plan = planDeLivraison({ evenement: "poussee", reference: "refs/heads/main", commit: COMMIT, azureActif: true });

    // Assert
    assert.deepEqual(plan.paliers, { dev: true, preprod: true, prod: false });
  });

  it("une demande manuelle déploie de « depuis » à « jusqu'à »", () => {
    // Act
    const plan = planDeLivraison({ evenement: "manuel", reference: "refs/tags/v1.0.0", commit: COMMIT, depuis: "preprod",
      jusqua: "prod", azureActif: true });

    // Assert
    assert.deepEqual(plan.paliers, { dev: false, preprod: true, prod: true });
  });

  it("une demande manuelle par défaut ne déploie que dev", () => {
    // Act
    const plan = planDeLivraison({ evenement: "manuel", reference: "refs/heads/develop", commit: COMMIT });

    // Assert
    assert.deepEqual(plan.paliers, { dev: true, preprod: false, prod: false });
  });

  it("refuse une demande manuelle au-delà de ce que la référence admet", () => {
    // Act & Assert
    assert.throws(() => planDeLivraison({ evenement: "manuel", reference: "refs/heads/develop", commit: COMMIT, jusqua: "prod" }),
      /ne peut pas aller jusqu'à prod \(au plus dev\)/u);
  });

  it("refuse « depuis » au-delà de « jusqu'à »", () => {
    // Act & Assert
    assert.throws(() => planDeLivraison({ evenement: "manuel", reference: "refs/tags/v1.0.0", commit: COMMIT, depuis: "prod",
      jusqua: "dev" }), /au-delà/u);
  });

  it("refuse un palier inconnu", () => {
    // Act & Assert
    assert.throws(() => planDeLivraison({ evenement: "manuel", reference: "refs/heads/main", commit: COMMIT, jusqua: "recette" }),
      /Palier inconnu : recette/u);
  });
});
