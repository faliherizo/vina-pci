import { mkdirSync, writeFileSync } from "node:fs";
import { join } from "node:path";
import { DOSSIER_FICHES, ecartsDesCasDeTests, fichesAttendues } from "../src/casDeTests.ts";

// Génère e2e/cas-de-tests/ (une fiche par critère de la section A) depuis donnees/cas-de-tests-a.json : npm run cas-de-tests.
const ecarts = ecartsDesCasDeTests();
if (ecarts.length > 0) {
  console.error(ecarts.join("\n"));
  process.exit(1);
}
mkdirSync(DOSSIER_FICHES, { recursive: true });
for (const [nom, contenu] of fichesAttendues()) writeFileSync(join(DOSSIER_FICHES, nom), contenu);
console.log(`${String(fichesAttendues().size)} fiches écrites dans ${DOSSIER_FICHES}`);
