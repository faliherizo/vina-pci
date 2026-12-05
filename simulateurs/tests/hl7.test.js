import assert from "node:assert/strict";
import { test } from "node:test";
import { accuse, champ, decadrer, encadrer, momentHl7, observation, segments } from "../src/hl7.js";

const MESSAGE = "MSH|^~\\&|PCI|PCI|SI-SPIN|ESV2|20261205120000||ORU^R01|C-1|P|2.5\rPID|1||D-1^^^I^MR||||19800101|F\rOBX|1|ST|PROGRAMME||BAC||||||F\r";

test("lit un champ de MSH en tenant compte du séparateur, et d'un autre segment par son rang", () => {
  // Act
  const lus = [champ(MESSAGE, "MSH", 9), champ(MESSAGE, "MSH", 10), champ(MESSAGE, "PID", 7), champ(MESSAGE, "PID", 8)];

  // Assert
  assert.deepEqual(lus, ["ORU^R01", "C-1", "19800101", "F"]);
});

test("rend une chaîne vide pour un segment ou un champ absent", () => {
  // Act
  const lus = [champ(MESSAGE, "OBR", 2), champ(MESSAGE, "PID", 40)];

  // Assert
  assert.deepEqual(lus, ["", ""]);
});

test("lit une observation par son identifiant OBX-3, vide si absente", () => {
  // Act
  const lus = [observation(MESSAGE, "PROGRAMME"), observation(MESSAGE, "ETAT")];

  // Assert
  assert.deepEqual(lus, ["BAC", ""]);
});

test("découpe les segments quels que soient les fins de ligne", () => {
  // Act
  const lus = segments("MSH|a\r\nPID|b\nOBX|c\r").map((champs) => champs[0]);

  // Assert
  assert.deepEqual(lus, ["MSH", "PID", "OBX"]);
});

test("l'accusé reprend le contrôle reçu, inverse émetteur et destinataire, et porte le texte du refus", () => {
  // Act
  const reponse = accuse(MESSAGE, "AE", "20261205120001", "Refus simulé");

  // Assert
  assert.equal(reponse, "MSH|^~\\&|SI-SPIN|ESV2|PCI|PCI|20261205120001||ACK|ACK-C-1|P|2.5\rMSA|AE|C-1|Refus simulé\r");
});

test("l'accusé sans texte s'arrête au contrôle, et prend la version 2.5 à défaut", () => {
  // Act
  const reponse = accuse("MSH|^~\\&|A|B|C|D|x||ADT^A08|K-9|P", "AA", "20261205120001");

  // Assert
  assert.equal(reponse, "MSH|^~\\&|C|D|A|B|20261205120001||ACK|ACK-K-9|P|2.5\rMSA|AA|K-9\r");
});

test("une trame MLLP encadrée se décadre à l'identique ; une trame incomplète ne rend rien", () => {
  // Act
  const trame = encadrer(MESSAGE);

  // Assert
  assert.equal(decadrer(`bruit${trame}`), MESSAGE);
  assert.equal(decadrer(trame.slice(0, -2)), undefined);
  assert.equal(decadrer(MESSAGE), undefined);
});

test("formate un instant en moment HL7 UTC", () => {
  // Act
  const moment = momentHl7(Date.UTC(2026, 11, 5, 8, 30, 15));

  // Assert
  assert.equal(moment, "20261205083015");
});
