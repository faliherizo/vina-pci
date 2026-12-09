import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { EXIGENCES_FONCTIONNELLES } from "./donnees";

const RACINE = join(import.meta.dirname, "..", "..");
const CRITERE = /^\| (A\.\d+\.\d+(?:\.\d+)?) \|/gmu;

/** Identifiants des critères de la section A de l'annexe 7.00, dans l'ordre du document. */
export function criteresDeLAnnexe(): readonly string[] {
  return [...readFileSync(join(RACINE, EXIGENCES_FONCTIONNELLES.source), "utf8").matchAll(CRITERE)].map((ligne) => ligne[1] ?? "");
}

/** Le fichier cite l'identifiant tel quel, non comme préfixe d'un autre (A.1.2 n'est pas cité par « A.1.2.4 »). */
function cite(chemin: string, id: string): boolean {
  return new RegExp(`${id.replaceAll(".", "\\.")}(?![.\\d])`, "u").test(readFileSync(chemin, "utf8"));
}

/** Écarts d'une entrée : spécification absente ou qui ne cite pas le critère, fiche de scénarios absente. */
function ecartsDe(exigence: (typeof EXIGENCES_FONCTIONNELLES.exigences)[number]): readonly string[] {
  const specifications = exigence.specifications.flatMap((nom) => {
    const chemin = join(RACINE, "e2e", "tests", `${nom}.spec.ts`);
    if (!existsSync(chemin)) return [`${exigence.id} : spécification ${nom} absente`];
    return cite(chemin, exigence.id) ? [] : [`${exigence.id} : ${nom} ne cite pas le critère`];
  });
  const scenarios = exigence.scenarios.filter((fiche) => !existsSync(join(RACINE, "e2e", "scenarios", fiche)))
    .map((fiche) => `${exigence.id} : fiche ${fiche} absente`);
  return [...specifications, ...scenarios];
}

/** Écarts de la matrice : critères de l'annexe absents de la matrice, entrées hors annexe, et écarts de chaque entrée. */
export function ecartsDeLaMatrice(): readonly string[] {
  const annexe = criteresDeLAnnexe();
  const matrice = EXIGENCES_FONCTIONNELLES.exigences.map((exigence) => exigence.id);
  return [...annexe.filter((id) => !matrice.includes(id)).map((id) => `${id} : absent de la matrice`),
    ...matrice.filter((id) => !annexe.includes(id)).map((id) => `${id} : absent de l'annexe`),
    ...EXIGENCES_FONCTIONNELLES.exigences.flatMap(ecartsDe)];
}
