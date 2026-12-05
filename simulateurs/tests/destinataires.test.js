import assert from "node:assert/strict";
import { beforeEach, test } from "node:test";
import { DestinatairesSimules, TYPE_CONTENU } from "../src/destinataires.js";
import { champ } from "../src/hl7.js";

const INSTANT = Date.UTC(2026, 11, 5, 12, 0, 0);
const ORU = ["MSH|^~\\&|PCI|PCI|SI-SPIN|ESV2|20261205120000||ORU^R01|C-1|P|2.5", "PID|1||D-1^^^I^MR||||19800101|F", "OBR|1|cas-1",
  "OBX|1|ST|PROGRAMME||BAC||||||F", "OBX|2|ST|INSTALLATION||i-1||||||F", "OBX|3|DT|DEBUT||20261201||||||F", "OBX|4|ST|ETAT||CONFIRME||||||F"]
  .join("\r");
const A08 = ["MSH|^~\\&|PCI|PCI|ADMISSION|I|20261205120000||ADT^A08|P-1|P|2.5", "PID|1||D-1^^^I^MR", "OBX|1|CWE|PORTEUR||SARM||||||F"].join("\r");
const ENTETES = { authorization: "Bearer secret-essai", "content-type": TYPE_CONTENU };
let simules;

beforeEach(() => { simules = new DestinatairesSimules({ jeton: "secret-essai", horloge: () => INSTANT }); });

const envoyer = (chemin, corps, entetes = ENTETES) => simules.traiter({ methode: "POST", chemin, entetes, corps });
const msa = (rendu) => [champ(rendu.hl7, "MSA", 1), champ(rendu.hl7, "MSA", 2), champ(rendu.hl7, "MSA", 3)];
const mode = (destination, choisi, texte) => simules.traiter({ methode: "POST", chemin: "/_essai/mode",
  corps: JSON.stringify({ destination, mode: choisi, texte }) });

test("SI-SPIN accepte un ORU^R01 complet par un accusé AA qui reprend le contrôle", () => {
  // Act
  const rendu = envoyer("/si-spin", ORU);

  // Assert
  assert.equal(rendu.statut, 200);
  assert.deepEqual(msa(rendu), ["AA", "C-1", ""]);
});

test("le système d'admission accepte un ADT^A08 portant l'OBX PORTEUR", () => {
  // Act
  const rendu = envoyer("/admission", A08);

  // Assert
  assert.deepEqual(msa(rendu), ["AA", "P-1", ""]);
});

for (const [champManquant, message] of [
  ["PID-7", ORU.replace("19800101", "")],
  ["PID-7", ORU.replace("19800101", "1980")],
  ["PID-8", ORU.replace("19800101|F", "19800101|")],
  ["OBX ETAT", ORU.replace("ETAT||CONFIRME", "ETAT||")],
  ["OBR-2", ORU.replace("OBR|1|cas-1", "OBR|1|")],
]) {
  test(`SI-SPIN rejette (AR) un message sans ${champManquant}, en le nommant`, () => {
    // Act
    const rendu = envoyer("/si-spin", message);

    // Assert
    assert.deepEqual(msa(rendu), ["AR", "C-1", `Champ obligatoire absent : ${champManquant}`]);
  });
}

test("un destinataire rejette (AR) un type de message autre que le sien", () => {
  // Act
  const rendu = envoyer("/admission", ORU);

  // Assert
  assert.deepEqual(msa(rendu), ["AR", "C-1", "Type attendu : ADT^A08"]);
});

test("sans le jeton porteur attendu : 401, rien n'est consigné", () => {
  // Act
  const rendu = envoyer("/si-spin", ORU, { "content-type": TYPE_CONTENU, authorization: "Bearer autre" });

  // Assert
  assert.equal(rendu.statut, 401);
  assert.deepEqual(simules.traiter({ methode: "GET", chemin: "/_essai/journal" }).json.elements, []);
});

test("sans jeton configuré, aucun jeton n'est exigé", () => {
  // Arrange
  simules = new DestinatairesSimules({ horloge: () => INSTANT });

  // Act
  const rendu = envoyer("/si-spin", ORU, { "content-type": TYPE_CONTENU });

  // Assert
  assert.deepEqual(msa(rendu), ["AA", "C-1", ""]);
});

test("un corps qui n'est pas du HL7 ER7 est refusé (415)", () => {
  // Act
  const rendu = envoyer("/si-spin", ORU, { ...ENTETES, "content-type": "application/json" });

  // Assert
  assert.equal(rendu.statut, 415);
});

test("un corps sans type de contenu est refusé (415)", () => {
  // Act
  const rendu = envoyer("/si-spin", ORU, { authorization: ENTETES.authorization });

  // Assert
  assert.equal(rendu.statut, 415);
});

test("en mode « refuser », un message valide reçoit AE avec le texte choisi, ou un texte par défaut", () => {
  // Arrange
  mode("si-spin", "refuser", "Programme non reconnu");
  mode("admission", "refuser");

  // Act
  const rendus = [envoyer("/si-spin", ORU), envoyer("/admission", A08)];

  // Assert
  assert.deepEqual(rendus.map(msa), [["AE", "C-1", "Programme non reconnu"], ["AE", "P-1", "Refus simulé"]]);
});

test("en mode « indisponible », le destinataire répond 503 (la plateforme reprendra plus tard)", () => {
  // Arrange
  mode("si-spin", "indisponible");

  // Act
  const rendu = envoyer("/si-spin", ORU);

  // Assert
  assert.equal(rendu.statut, 503);
});

test("une clé d'idempotence déjà reçue rend le même accusé sans nouvelle entrée au journal", () => {
  // Arrange
  const entetes = { ...ENTETES, "idempotency-key": "cas-1/2026-12-05" };
  const premier = envoyer("/si-spin", ORU, entetes);
  mode("si-spin", "refuser");

  // Act
  const second = envoyer("/si-spin", ORU, entetes);

  // Assert
  assert.equal(second.hl7, premier.hl7);
  assert.equal(simules.traiter({ methode: "GET", chemin: "/_essai/journal" }).json.elements.length, 1);
});

test("le journal ne garde que des métadonnées : jamais le dossier, la date de naissance ni le sexe", () => {
  // Arrange
  envoyer("/si-spin", ORU);

  // Act
  const journal = simules.traiter({ methode: "GET", chemin: "/_essai/journal" }).json.elements;

  // Assert
  assert.deepEqual(journal, [{ destination: "si-spin", controle: "C-1", type: "ORU^R01", issue: "AA", motif: "",
    recuLe: "2026-12-05T12:00:00.000Z" }]);
  assert.doesNotMatch(JSON.stringify(journal), /D-1|19800101/);
});

test("le journal est borné aux 1000 dernières réceptions", () => {
  // Arrange
  for (let rang = 0; rang < 1001; rang += 1) envoyer("/si-spin", ORU.replace("|C-1|", `|C-${rang}|`));

  // Act
  const journal = simules.traiter({ methode: "GET", chemin: "/_essai/journal" }).json.elements;

  // Assert
  assert.equal(journal.length, 1000);
  assert.equal(journal[0].controle, "C-1");
});

test("la réinitialisation remet chaque destinataire en mode « accepter » et vide le journal", () => {
  // Arrange
  mode("si-spin", "indisponible");
  envoyer("/admission", A08);

  // Act
  const rendu = simules.traiter({ methode: "POST", chemin: "/_essai/reinitialiser" });

  // Assert
  assert.equal(rendu.statut, 204);
  assert.deepEqual(msa(envoyer("/si-spin", ORU)), ["AA", "C-1", ""]);
  assert.equal(simules.traiter({ methode: "GET", chemin: "/_essai/journal" }).json.elements.length, 1);
});

for (const [cas, corps] of [["un JSON illisible", "{"], ["une destination inconnue", JSON.stringify({ destination: "x", mode: "accepter" })],
  ["un mode inconnu", JSON.stringify({ destination: "si-spin", mode: "planter" })]]) {
  test(`le changement de mode refuse ${cas} (400)`, () => {
    // Act
    const rendu = simules.traiter({ methode: "POST", chemin: "/_essai/mode", corps });

    // Assert
    assert.equal(rendu.statut, 400);
  });
}

for (const [methode, chemin, statut] of [["GET", "/sante", 200], ["GET", "/inconnu", 404], ["GET", "/si-spin", 405],
  ["DELETE", "/_essai/journal", 404]]) {
  test(`${methode} ${chemin} répond ${statut}`, () => {
    // Act
    const rendu = simules.traiter({ methode, chemin });

    // Assert
    assert.equal(rendu.statut, statut);
  });
}
