// ST-55 (ADR 0055) — tests du script de résolution du défi anti-robot (thème « pci »).
// Exécution : node --test --experimental-test-coverage identite-oidc/src/test/js/
"use strict";

const { describe, it } = require("node:test");
const assert = require("node:assert/strict");
const { createHash, webcrypto } = require("node:crypto");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const CHEMIN_SCRIPT = path.join(__dirname, "../../main/resources/theme/pci/login/resources/js/defi-anti-robot.js");
const defiAntiRobot = require(CHEMIN_SCRIPT);

const MESSAGES = { messageEnCours: "en cours", messageTermine: "terminée", messageImpossible: "impossible" };

function empreinte(texte) {
  return createHash("sha256").update(texte, "utf8").digest("hex");
}

function defiDe(sel, secret, borne) {
  return { algorithme: "SHA-256", sel, empreinte: empreinte(sel + secret), borne: String(borne), ...MESSAGES };
}

/** Doublure minimale du DOM : un formulaire, son champ caché porteur du défi et la zone d'état. */
function pageAvec(donnees, { requestSubmit = true, sansEtat = false } = {}) {
  const ecouteurs = [];
  const soumissions = [];
  const formulaire = {
    addEventListener: (type, ecouteur, capture) => ecouteurs.push({ type, ecouteur, capture }),
    submit: () => soumissions.push("submit")
  };
  if (requestSubmit) {
    formulaire.requestSubmit = () => soumissions.push("requestSubmit");
  }
  const champ = { form: formulaire, value: "", dataset: { ...donnees } };
  const etat = { textContent: "" };
  const elements = { "pci-defi-reponse": champ, "pci-defi-etat": sansEtat ? null : etat };
  const document = { getElementById: (id) => elements[id] ?? null };
  return { document, champ, etat, ecouteurs, soumissions };
}

function evenementSoumission() {
  const evenement = { empeche: false, arrete: false };
  evenement.preventDefault = () => { evenement.empeche = true; };
  evenement.stopImmediatePropagation = () => { evenement.arrete = true; };
  return evenement;
}

describe("sha256Hex (implémentation de repli)", () => {
  it("rend la même empreinte que node:crypto, sur un ou plusieurs blocs et en UTF-8", () => {
    // Arrange
    const textes = ["", "abc", "a".repeat(55), "b".repeat(56), "c".repeat(64), "d".repeat(130), "Vérification é…", "0f3c2b1a12345"];

    // Act
    const obtenues = textes.map(defiAntiRobot.sha256Hex);

    // Assert
    assert.deepEqual(obtenues, textes.map(empreinte));
  });
});

describe("resoudre", () => {
  it("trouve le nombre secret avec Web Crypto", async () => {
    // Arrange
    const defi = { sel: "a1b2c3", empreinte: empreinte("a1b2c3" + 4321), borne: 5000 };

    // Act
    const nombre = await defiAntiRobot.resoudre(defi, defiAntiRobot.calculateurWebCrypto(webcrypto.subtle));

    // Assert
    assert.equal(nombre, 4321);
  });

  it("trouve le nombre secret égal à la borne, dans le dernier lot", async () => {
    // Arrange
    const defi = { sel: "ff00", empreinte: empreinte("ff00" + 4001), borne: 4001 };

    // Act
    const nombre = await defiAntiRobot.resoudre(defi, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(nombre, 4001);
  });

  it("rend null quand aucun nombre de la borne ne convient", async () => {
    // Arrange
    const defi = { sel: "00", empreinte: empreinte("00" + 9999), borne: 10 };

    // Act
    const nombre = await defiAntiRobot.resoudre(defi, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(nombre, null);
  });

  // La durée n'est pas assertée : elle dépend de la charge du poste (mesures dans la fiche ST-55 et le guide d'exploitation).
  it("résout un défi à la difficulté par défaut (100 000) dont le secret est dans le dernier lot", async () => {
    // Arrange
    const defi = { sel: "c0ffee", empreinte: empreinte("c0ffee" + 99999), borne: 100000 };

    // Act
    const nombre = await defiAntiRobot.resoudre(defi, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(nombre, 99999);
  });
});

describe("calculateurPour", () => {
  it("choisit Web Crypto dans un contexte sécurisé", async () => {
    // Arrange
    const fenetre = { crypto: { subtle: webcrypto.subtle } };

    // Act
    const calculer = defiAntiRobot.calculateurPour(fenetre);

    // Assert
    assert.equal(await calculer("abc"), empreinte("abc"));
    assert.notEqual(calculer, defiAntiRobot.sha256Hex);
  });

  it("se replie sur l'implémentation JavaScript sans Web Crypto", () => {
    // Arrange
    const fenetre = { crypto: {} };

    // Act
    const calculer = defiAntiRobot.calculateurPour(fenetre);

    // Assert
    assert.equal(calculer, defiAntiRobot.sha256Hex);
  });
});

describe("brancher", () => {
  it("ne fait rien sur une page sans défi", () => {
    // Arrange
    const document = { getElementById: () => null };

    // Act
    const resolution = defiAntiRobot.brancher(document, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(resolution, null);
  });

  it("annonce la vérification, dépose la solution et annonce la fin", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 77, 2000));

    // Act
    const resolution = defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);
    const annonceInitiale = page.etat.textContent;
    await resolution;

    // Assert
    assert.equal(annonceInitiale, "en cours");
    assert.equal(page.champ.value, "77");
    assert.equal(page.etat.textContent, "terminée");
  });

  it("retient une soumission faite avant la fin, puis la relance une fois la solution déposée", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 1500, 2000));
    const resolution = defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);
    const { type, ecouteur, capture } = page.ecouteurs[0];
    const evenement = evenementSoumission();

    // Act
    ecouteur(evenement);
    await resolution;
    await new Promise((suite) => setImmediate(suite));

    // Assert
    assert.deepEqual([type, capture, evenement.empeche, evenement.arrete], ["submit", true, true, true]);
    assert.equal(page.champ.value, "1500");
    assert.deepEqual(page.soumissions, ["requestSubmit"]);
  });

  it("laisse passer la soumission une fois la solution trouvée", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 3, 2000));
    await defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);
    const evenement = evenementSoumission();

    // Act
    page.ecouteurs[0].ecouteur(evenement);

    // Assert
    assert.equal(evenement.empeche, false);
    assert.deepEqual(page.soumissions, []);
  });

  it("soumet par submit() quand requestSubmit n'existe pas", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 3, 2000), { requestSubmit: false });
    const resolution = defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);

    // Act
    page.ecouteurs[0].ecouteur(evenementSoumission());
    await resolution;
    await new Promise((suite) => setImmediate(suite));

    // Assert
    assert.deepEqual(page.soumissions, ["submit"]);
  });

  it("annonce l'impossibilité pour un algorithme inconnu, sans déposer de réponse (le serveur refusera)", async () => {
    // Arrange
    const page = pageAvec({ ...defiDe("abcd", 3, 2000), algorithme: "MD5" });

    // Act
    const nombre = await defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(nombre, null);
    assert.equal(page.champ.value, "");
    assert.equal(page.etat.textContent, "impossible");
  });

  it("ne soumet jamais sans réponse quand la résolution échoue après une soumission anticipée", async () => {
    // Arrange
    const page = pageAvec({ ...defiDe("abcd", 3, 2000), algorithme: "MD5" });
    const resolution = defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);
    const evenement = evenementSoumission();

    // Act
    page.ecouteurs[0].ecouteur(evenement);
    await resolution;
    await new Promise((suite) => setImmediate(suite));

    // Assert
    assert.equal(evenement.empeche, true);
    assert.deepEqual(page.soumissions, []);
    assert.equal(page.etat.textContent, "impossible");
  });

  it("retient une soumission faite après l'échec et annonce de nouveau le message exact (WCAG 3.3.3)", async () => {
    // Arrange
    const page = pageAvec({ ...defiDe("abcd", 3, 2000), algorithme: "MD5" });
    await defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);
    page.etat.textContent = "";
    const evenement = evenementSoumission();

    // Act
    page.ecouteurs[0].ecouteur(evenement);

    // Assert
    assert.deepEqual([evenement.empeche, evenement.arrete], [true, true]);
    assert.deepEqual(page.soumissions, []);
    assert.equal(page.etat.textContent, "impossible");
  });

  it("annonce l'impossibilité pour un défi incomplet ou une borne illisible", async () => {
    // Arrange
    const pages = [
      pageAvec({ ...defiDe("abcd", 3, 2000), sel: "" }),
      pageAvec({ ...defiDe("abcd", 3, 2000), empreinte: "" }),
      pageAvec({ ...defiDe("abcd", 3, 2000), borne: "beaucoup" }),
      pageAvec({ ...defiDe("abcd", 3, 2000), borne: "0" })
    ];

    // Act
    const nombres = await Promise.all(pages.map((page) => defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex)));

    // Assert
    assert.deepEqual(nombres, [null, null, null, null]);
    assert.deepEqual(pages.map((page) => page.etat.textContent), ["impossible", "impossible", "impossible", "impossible"]);
  });

  it("annonce l'impossibilité quand le calcul d'empreinte échoue", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 3, 2000));
    const calculer = () => Promise.reject(new Error("Web Crypto indisponible"));

    // Act
    const nombre = await defiAntiRobot.brancher(page.document, calculer);

    // Assert
    assert.equal(nombre, null);
    assert.equal(page.etat.textContent, "impossible");
  });

  it("fonctionne sans zone d'état", async () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 9, 2000), { sansEtat: true });

    // Act
    const nombre = await defiAntiRobot.brancher(page.document, defiAntiRobot.sha256Hex);

    // Assert
    assert.equal(nombre, 9);
    assert.equal(page.champ.value, "9");
  });
});

describe("demarrer", () => {
  it("attend le chargement du document avant de brancher le défi", () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 3, 2000));
    const attentes = [];
    page.document.readyState = "loading";
    page.document.addEventListener = (type, ecouteur) => attentes.push({ type, ecouteur });

    // Act
    defiAntiRobot.demarrer({ document: page.document, crypto: {} });

    // Assert
    assert.equal(attentes.length, 1);
    assert.equal(attentes[0].type, "DOMContentLoaded");
    assert.equal(page.etat.textContent, "");
  });

  it("démarre de lui-même quand le navigateur charge le script (sans module CommonJS)", () => {
    // Arrange
    const source = fs.readFileSync(CHEMIN_SCRIPT, "utf8");
    const page = pageAvec(defiDe("abcd", 3, 2000));
    page.document.readyState = "complete";
    const fenetre = { document: page.document, crypto: {} };

    // Act
    vm.runInNewContext(source, { window: fenetre, TextEncoder, Uint8Array, Uint32Array, Promise, setTimeout, Math, Number },
      { filename: CHEMIN_SCRIPT });

    // Assert
    assert.equal(page.etat.textContent, "en cours");
  });

  it("branche le défi tout de suite sur un document déjà chargé", () => {
    // Arrange
    const page = pageAvec(defiDe("abcd", 3, 2000));
    page.document.readyState = "interactive";

    // Act
    defiAntiRobot.demarrer({ document: page.document, crypto: { subtle: webcrypto.subtle } });

    // Assert
    assert.equal(page.etat.textContent, "en cours");
    assert.equal(page.ecouteurs.length, 1);
  });
});
