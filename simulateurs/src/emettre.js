import { readFileSync } from "node:fs";
import { parseArgs } from "node:util";
import { champ } from "./hl7.js";
import { envoyerMllp } from "./mllp.js";
import { messagesDuScenario, valeursFictives } from "./scenarios.js";

/**
 * Émetteur des systèmes sources simulés (ST-44) : envoie un scénario HL7 fictif en MLLP à l'écouteur de la plateforme et affiche
 * l'accusé de chaque message. Exemple : npm run emettre -- eclinibase-sejour --port 25751 --unite URG --unite-destination MED
 */
const { values: options, positionals } = parseArgs({
  allowPositionals: true,
  options: {
    hote: { type: "string", default: "127.0.0.1" },
    port: { type: "string", default: "25751" },
    etablissement: { type: "string" },
    unite: { type: "string" },
    "unite-destination": { type: "string" },
    organisme: { type: "string" },
    acte: { type: "string" },
    chirurgien: { type: "string" },
    clinique: { type: "string" },
  },
});
const donnees = JSON.parse(readFileSync(new URL("../donnees/scenarios.json", import.meta.url), "utf8"));
const nom = positionals[0];
if (nom === undefined) {
  process.stdout.write(`Scénarios : ${Object.entries(donnees.scenarios).map(([cle, { systeme }]) => `\n  ${cle} — ${systeme}`).join("")}\n`);
  process.exit(0);
}
const valeurs = valeursFictives({ parametres: { etablissement: options.etablissement, unite: options.unite,
  uniteDestination: options["unite-destination"], organisme: options.organisme,
  acte: options.acte, chirurgien: options.chirurgien, clinique: options.clinique } });
for (const message of messagesDuScenario(donnees, nom, valeurs)) {
  const reponse = await envoyerMllp({ hote: options.hote, port: Number(options.port), message });
  process.stdout.write(`${champ(message, "MSH", 9)} ${champ(message, "MSH", 10)} → MSA ${champ(reponse, "MSA", 1)} ${champ(reponse, "MSA", 3)}\n`);
}
