import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { EXIGENCES_CATALOGUE, EXIGENCES_FONCTIONNELLES, EXIGENCES_TECHNIQUES } from "./donnees";

const RACINE = join(import.meta.dirname, "..", "..");

/** Matrice contrôlée : document source, forme d'une ligne d'exigence, entrées et leurs preuves. */
interface Matrice {
  readonly source: string;
  readonly ligne: RegExp;
  readonly exigences: readonly {
    readonly id: string; readonly specifications: readonly string[]; readonly scenarios?: readonly string[]; readonly preuves?: readonly string[];
  }[];
}

/** Annexe 7.00, section A (critères de conformité) et catalogue de travail EF/EFT (02_exigences). */
const ANNEXE: Matrice = { ...EXIGENCES_FONCTIONNELLES, ligne: /^\| (A\.\d+\.\d+(?:\.\d+)?) \|/gmu };
const CATALOGUE: Matrice = { ...EXIGENCES_CATALOGUE, ligne: /^\| (EFT?-\d{3}) \|/gmu };
/** Annexe 7.00, section B (exigences techniques, d'exploitation et contractuelles). */
const TECHNIQUE: Matrice = { ...EXIGENCES_TECHNIQUES, ligne: /^\| (B\.\d+\.\d+) \|/gmu };

/** Identifiants des exigences du document source, dans son ordre. */
function identifiants(matrice: Matrice): readonly string[] {
  return [...readFileSync(join(RACINE, matrice.source), "utf8").matchAll(matrice.ligne)].map((ligne) => ligne[1] ?? "");
}

/** Le fichier cite l'identifiant tel quel, non comme préfixe d'un autre (A.1.2 n'est pas cité par « A.1.2.4 »). */
function cite(chemin: string, id: string): boolean {
  return new RegExp(`${id.replaceAll(".", "\\.")}(?![.\\d])`, "u").test(readFileSync(chemin, "utf8"));
}

/** Écarts d'une entrée : spécification absente ou qui ne cite pas l'exigence, fiche de scénarios ou pièce absente. */
function ecartsDe(exigence: Matrice["exigences"][number]): readonly string[] {
  const specifications = exigence.specifications.flatMap((nom) => {
    const chemin = join(RACINE, "e2e", "tests", `${nom}.spec.ts`);
    if (!existsSync(chemin)) return [`${exigence.id} : spécification ${nom} absente`];
    return cite(chemin, exigence.id) ? [] : [`${exigence.id} : ${nom} ne cite pas l'exigence`];
  });
  const scenarios = (exigence.scenarios ?? []).filter((fiche) => !existsSync(join(RACINE, "e2e", "scenarios", fiche)))
    .map((fiche) => `${exigence.id} : fiche ${fiche} absente`);
  const preuves = (exigence.preuves ?? []).filter((piece) => !existsSync(join(RACINE, piece)))
    .map((piece) => `${exigence.id} : pièce ${piece} absente`);
  return [...specifications, ...scenarios, ...preuves];
}

/** Écarts d'une matrice : exigences du document absentes de la matrice, entrées hors document, et écarts de chaque entrée. */
function ecarts(matrice: Matrice): readonly string[] {
  const document = identifiants(matrice);
  const entrees = matrice.exigences.map((exigence) => exigence.id);
  return [...document.filter((id) => !entrees.includes(id)).map((id) => `${id} : absent de la matrice`),
    ...entrees.filter((id) => !document.includes(id)).map((id) => `${id} : absent du document`),
    ...matrice.exigences.flatMap(ecartsDe)];
}

/** Identifiants des critères de la section A de l'annexe 7.00, dans l'ordre du document. */
export const criteresDeLAnnexe = (): readonly string[] => identifiants(ANNEXE);

/** Écarts de la matrice de l'annexe 7.00 (section A). */
export const ecartsDeLaMatrice = (): readonly string[] => ecarts(ANNEXE);

/** Identifiants du catalogue de travail (EF-*, EFT-*), dans l'ordre du document. */
export const exigencesDuCatalogue = (): readonly string[] => identifiants(CATALOGUE);

/** Écarts de la matrice du catalogue de travail. */
export const ecartsDuCatalogue = (): readonly string[] => ecarts(CATALOGUE);

/** Identifiants des critères de la section B de l'annexe 7.00, dans l'ordre du document. */
export const criteresTechniques = (): readonly string[] => identifiants(TECHNIQUE);

/** Écarts de la matrice de l'annexe 7.00 (section B). */
export const ecartsTechniques = (): readonly string[] => ecarts(TECHNIQUE);
