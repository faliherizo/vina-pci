import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { champ } from "../src/hl7.js";
import { messagesDuScenario, rendre, valeursFictives } from "../src/scenarios.js";

const DONNEES = JSON.parse(readFileSync(new URL("../donnees/scenarios.json", import.meta.url), "utf8"));
const VALEURS = valeursFictives({ aleatoire: () => 0.123456, horloge: () => Date.UTC(2026, 11, 5, 8, 30), parametres: { unite: "MED" } });

test("les valeurs fictives sont reproductibles avec un aléatoire et une horloge injectés", () => {
  // Act
  const valeurs = valeursFictives({ aleatoire: () => 0.123456, horloge: () => Date.UTC(2026, 11, 5, 8, 30), parametres: { unite: "MED" } });

  // Assert
  assert.deepEqual(valeurs, { etablissement: "E2E-MLLP", unite: "MED", uniteDestination: "MED", organisme: "SARM", acte: "1VG87LA",
    chirurgien: "CHIR-SIM", clinique: "CLIN-SIM", dossier: "SIM-123456",
    nam: "FICT12345612", nom: "Fictif", prenom: "Simule123456", naissance: "19800101", sexe: "F", visite: "VSIM-123456",
    prelevement: "PSIM-123456", rendezVous: "RDV-SIM-123456", debutRendezVous: "202612120830", debutDeplace: "202612130830",
    moment: "202612050830" });
});

test("les paramètres de la ligne de commande remplacent les valeurs par défaut", () => {
  // Act
  const valeurs = valeursFictives({ parametres: { etablissement: "HULL", uniteDestination: "SI", organisme: "ERV", acte: "1HZ85",
    chirurgien: "C-9", clinique: "CLIN-9" } });

  // Assert
  assert.deepEqual([valeurs.etablissement, valeurs.unite, valeurs.uniteDestination, valeurs.organisme, valeurs.acte, valeurs.chirurgien,
    valeurs.clinique],
    ["HULL", "URG", "SI", "ERV", "1HZ85", "C-9", "CLIN-9"]);
  assert.match(valeurs.dossier, /^SIM-\d{6}$/);
});

test("un séjour eClinibase enchaîne A01, A02 et A03 pour le même dossier, chacun avec son contrôle", () => {
  // Act
  const messages = messagesDuScenario(DONNEES, "eclinibase-sejour", VALEURS);

  // Assert
  assert.deepEqual(messages.map((message) => champ(message, "MSH", 9)), ["ADT^A01", "ADT^A02", "ADT^A03"]);
  assert.deepEqual(messages.map((message) => champ(message, "MSH", 10)), ["SIM-123456-1", "SIM-123456-2", "SIM-123456-3"]);
  assert.ok(messages.every((message) => champ(message, "PID", 3).startsWith("SIM-123456^^^E2E-MLLP^MR~FICT12345612^^^RAMQ^JHN")));
  assert.equal(champ(messages[2], "PV1", 45), "202612050830");
});

test("un acte du dossier opératoire suit l'admission en BAR^P12, code PR1-3, moment PR1-5 et chirurgien PR1-11 (ST-46)", () => {
  // Act
  const messages = messagesDuScenario(DONNEES, "bloc-acte", VALEURS);

  // Assert
  assert.deepEqual(messages.map((message) => champ(message, "MSH", 9)), ["ADT^A01", "BAR^P12"]);
  assert.deepEqual([champ(messages[1], "PR1", 3), champ(messages[1], "PR1", 5), champ(messages[1], "PR1", 11)],
    ["1VG87LA^Intervention^CCI", "202612050830", "CHIR-SIM"]);
  assert.ok(champ(messages[1], "PID", 3).startsWith("SIM-123456^^^E2E-MLLP^MR"));
});

test("un rendez-vous eRDV suit l'admission en SIU^S12, puis est déplacé (S13) et annulé (S15) sous le même identifiant (ST-51)", () => {
  // Act
  const messages = messagesDuScenario(DONNEES, "erdv-rendez-vous", VALEURS);

  // Assert
  assert.deepEqual(messages.map((message) => champ(message, "MSH", 9)), ["ADT^A01", "SIU^S12", "SIU^S13", "SIU^S15"]);
  assert.deepEqual(messages.slice(1).map((message) => champ(message, "SCH", 2)), Array(3).fill("RDV-SIM-123456^ERDV"));
  assert.deepEqual(messages.slice(1).map((message) => champ(message, "SCH", 11)),
    ["^^^202612120830", "^^^202612130830", "^^^202612130830"]);
  assert.equal(champ(messages[1], "AIL", 3), "CLIN-SIM^^^E2E-MLLP");
});

test("chaque scénario se rend sans champ manquant, en HL7 v2.5", () => {
  // Act
  const messages = Object.keys(DONNEES.scenarios).flatMap((nom) => messagesDuScenario(DONNEES, nom, VALEURS));

  // Assert
  assert.ok(messages.length >= Object.keys(DONNEES.scenarios).length);
  assert.ok(messages.every((message) => champ(message, "MSH", 12) === "2.5" && !message.includes("{")));
});

test("l'urgence Medurge est une inscription A04 de classe E", () => {
  // Act
  const [message] = messagesDuScenario(DONNEES, "medurge-urgence", VALEURS);

  // Assert
  assert.deepEqual([champ(message, "MSH", 3), champ(message, "MSH", 9), champ(message, "PV1", 2)], ["ECLINIBASE", "ADT^A04", "E"]);
});

test("un scénario inconnu est refusé en nommant les scénarios connus", () => {
  // Act & Assert
  assert.throws(() => messagesDuScenario(DONNEES, "gic", VALEURS), /Scénario inconnu : gic \(connus : eclinibase-admission/);
});

test("un champ de gabarit non fourni est une erreur, jamais un champ vide", () => {
  // Act & Assert
  assert.throws(() => rendre(["PID|1||{dossier}"], {}), /Champ HL7 \{dossier\} non fourni/);
});
