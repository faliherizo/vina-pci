import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";
import casDeTests from "../donnees/cas-de-tests-a.json" with { type: "json" };
import exigencesFonctionnelles from "../donnees/exigences-fonctionnelles.json" with { type: "json" };

/**
 * Fiches de cas de tests de la section A de l'annexe 7.00 : une fiche Markdown par critère, générée depuis
 * donnees/cas-de-tests-a.json (fonctionnalités vérifiées → cas → test Playwright et jeu de données JSON). Le générateur
 * (outils/generer-cas-de-tests.ts) les écrit ; a00 vérifie qu'elles sont à jour et que chaque test cité existe.
 */

const E2E = join(import.meta.dirname, "..");
export const DOSSIER_FICHES = join(E2E, "cas-de-tests");

interface Cas {
  readonly spec: string;
  readonly tests: readonly string[];
  readonly scenario: readonly string[];
}

interface Fonctionnalite {
  readonly fonctionnalite: string;
  readonly cas: readonly string[];
}

const CAS: Readonly<Record<string, Cas>> = casDeTests.cas;
const CRITERES: Readonly<Record<string, readonly Fonctionnalite[]>> = casDeTests.criteres;
const EXIGENCES = exigencesFonctionnelles.exigences;

const source = (chemin: string): string => readFileSync(join(E2E, chemin), "utf8");

/** Fichier JSON de chaque constante exportée par src/donnees.ts (`export const ST04 = { ...st04` → donnees/st04-….json). */
function fichiersDesConstantes(): ReadonlyMap<string, string> {
  const donnees = source("src/donnees.ts");
  const imports = new Map([...donnees.matchAll(/^import (\w+) from "\.\.\/donnees\/([^"]+\.json)"/gmu)].map((m) => [m[1] ?? "", m[2] ?? ""]));
  const fichiers = new Map<string, string>();
  for (const [, constante = "", variable = ""] of donnees.matchAll(/^export const (\w+) = (?:\{\s*\.\.\.)?(\w+)/gmu)) {
    const fichier = imports.get(variable);
    if (fichier !== undefined) fichiers.set(constante, fichier);
  }
  return fichiers;
}

const FICHIERS = fichiersDesConstantes();

/** Jeux de données JSON d'une spécification : ceux des constantes qu'elle importe de src/donnees. */
export function donneesDeLaSpec(spec: string): readonly string[] {
  const texte = source(`tests/${spec}.spec.ts`);
  const noms = [...texte.matchAll(/import \{([^}]*)\} from "\.\.\/src\/donnees"/gu)].flatMap((m) => (m[1] ?? "").split(","))
    .map((nom) => nom.trim()).filter((nom) => /^[A-Z0-9_]+$/u.test(nom));
  return [...new Set(noms.map((nom) => FICHIERS.get(nom)).filter((fichier): fichier is string => fichier !== undefined))].sort();
}

/** Titres déclarés par une spécification : littéraux exacts, gabarits `…${x}…` traduits en motifs. */
function titresDeLaSpec(spec: string): { readonly exacts: ReadonlySet<string>; readonly gabarits: readonly RegExp[] } {
  const texte = source(`tests/${spec}.spec.ts`).replaceAll(/"\s*\+\s*"/gu, "");
  const exacts = new Set([...texte.matchAll(/\btest\(\s*"((?:[^"\\]|\\.)*)"/gu)].map((m) => (m[1] ?? "").replaceAll('\\"', '"')));
  const gabarits = [...texte.matchAll(/\btest\(\s*`([^`]*)`/gu)].map((m) => {
    const morceaux = (m[1] ?? "").split(/\$\{[^}]*\}/u).map((morceau) => morceau.replaceAll(/[.*+?^${}()|[\]\\]/gu, "\\$&"));
    return new RegExp(`^${morceaux.join(".+")}$`, "u");
  });
  return { exacts, gabarits };
}

/** Écarts d'un critère : aucune fonctionnalité, cas inconnu, spécification de la matrice sans cas dans la fiche. */
function ecartsDuCritere(exigence: (typeof EXIGENCES)[number]): readonly string[] {
  const fonctionnalites = CRITERES[exigence.id] ?? [];
  const ids = fonctionnalites.flatMap((f) => f.cas);
  const specs = new Set(ids.map((id) => CAS[id]?.spec));
  return [
    ...(fonctionnalites.length === 0 ? [`${exigence.id} : aucune fonctionnalité vérifiée`] : []),
    ...ids.filter((id) => CAS[id] === undefined).map((id) => `${exigence.id} : cas ${id} inconnu`),
    ...exigence.specifications.filter((spec) => !specs.has(spec))
      .map((spec) => `${exigence.id} : la spécification ${spec} de la matrice n'a aucun cas dans la fiche`),
  ];
}

/** Écarts d'un cas : spécification absente, test absent, aucun jeu de données JSON, scénario sans action ni résultat. */
function ecartsDuCas(id: string, cas: Cas): readonly string[] {
  if (!existsSync(join(E2E, "tests", `${cas.spec}.spec.ts`))) return [`${id} : spécification ${cas.spec} absente`];
  const { exacts, gabarits } = titresDeLaSpec(cas.spec);
  const estComplet = cas.scenario.some((etape) => etape.startsWith("Lorsqu")) && cas.scenario.some((etape) => etape.startsWith("Alors"));
  return [
    ...cas.tests.filter((titre) => !exacts.has(titre) && !gabarits.some((gabarit) => gabarit.test(titre)))
      .map((titre) => `${id} : test « ${titre} » absent de ${cas.spec}`),
    ...(donneesDeLaSpec(cas.spec).length === 0 ? [`${id} : ${cas.spec} n'importe aucun jeu de données JSON`] : []),
    ...(estComplet ? [] : [`${id} : scénario sans « Lorsque » ou sans « Alors »`]),
  ];
}

/** Écarts de la source des fiches, critère par critère puis cas par cas. */
export function ecartsDesCasDeTests(): readonly string[] {
  return [...EXIGENCES.flatMap(ecartsDuCritere), ...Object.entries(CAS).flatMap(([id, cas]) => ecartsDuCas(id, cas))];
}

const AVERTISSEMENT = "> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par "
  + "`npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque "
  + "test cité existe.";

function rendreCas(id: string, cas: Cas): string {
  const donnees = donneesDeLaSpec(cas.spec).map((fichier) => `[\`e2e/donnees/${fichier}\`](../donnees/${fichier})`).join(", ");
  const tests = cas.tests.map((titre) => `« ${titre} »`).join(" ; ");
  // -g de Playwright est une expression régulière : les parenthèses et points des titres s'échappent.
  const motif = (cas.tests[0] ?? "").replaceAll(/[.*+?^${}()|[\]\\]/gu, "\\$&");
  const filtre = cas.tests.length === 1 ? ` -g ${JSON.stringify(motif)}` : "";
  const etapes = cas.scenario.map((etape) => `    ${etape}`).join("\n");
  return [`### ${id}`, "",
    `- **Spécification** : [\`e2e/tests/${cas.spec}.spec.ts\`](../tests/${cas.spec}.spec.ts)`,
    `- **Test${cas.tests.length > 1 ? "s" : ""} Playwright** : ${tests}`,
    `- **Données** : ${donnees}`,
    `- **Exécution** : \`cd e2e && npx playwright test tests/${cas.spec}.spec.ts${filtre}\``, "",
    "```gherkin", "# language: fr", `Scénario: ${cas.tests[0] ?? id}`, etapes, "```", ""].join("\n");
}

/** Fiche Markdown d'un critère de la section A. */
export function rendreFiche(critere: string): string {
  const exigence = EXIGENCES.find((e) => e.id === critere);
  const fonctionnalites = CRITERES[critere] ?? [];
  const ids = [...new Set(fonctionnalites.flatMap((f) => f.cas))];
  const lignes = fonctionnalites.map((f, rang) => `| F${String(rang + 1)} | ${f.fonctionnalite} | ${f.cas.join(", ")} |`);
  return [`# ${critere} — ${exigence?.exigence ?? ""}`, "",
    `**Critère** de l'annexe 7.00, section A · **${exigence?.obligatoire === true ? "Obligatoire" : "Souhaitable"}** · `
      + `${String(fonctionnalites.length)} fonctionnalités vérifiées par ${String(ids.length)} cas de tests.`, "",
    AVERTISSEMENT, "",
    "Chaque cas s'exécute aux largeurs de référence (390, 768, 1280, 1680 px) et sur mobile, sauf restriction notée dans sa "
      + "spécification ; chaque écran traversé passe `verifierConformite` (axe-core WCAG 2.2 AA, débordement, chevauchements, cibles).", "",
    "## Fonctionnalités vérifiées", "", "| # | Fonctionnalité | Cas de tests |", "|---|---|---|", ...lignes, "",
    "## Cas de tests", "", ...ids.map((id) => rendreCas(id, CAS[id] ?? { spec: "", tests: [], scenario: [] }))].join("\n");
}

/** Index des fiches. */
export function rendreIndex(): string {
  const lignes = EXIGENCES.map((e) => {
    const fonctionnalites = CRITERES[e.id] ?? [];
    const cas = new Set(fonctionnalites.flatMap((f) => f.cas)).size;
    return `| [${e.id}](${e.id}.md) | ${e.exigence} | ${e.obligatoire ? "Oui" : "Souhaitable"} | ${String(fonctionnalites.length)} | ${String(cas)} |`;
  });
  return ["# Cas de tests des exigences fonctionnelles (annexe 7.00, section A)", "",
    AVERTISSEMENT.replaceAll("../donnees/", "../donnees/"), "",
    `${String(EXIGENCES.length)} critères, ${String(Object.keys(CAS).length)} cas de tests, chacun prouvé par un test Playwright `
      + "dont les données viennent d'un JSON de `e2e/donnees/`, validé au chargement par `e2e/src/donnees.ts`.", "",
    "| Critère | Exigence | Obligatoire | Fonctionnalités | Cas |", "|---|---|---|---|---|", ...lignes, ""].join("\n");
}

/** Fichiers attendus du dossier des fiches : nom → contenu. */
export function fichesAttendues(): ReadonlyMap<string, string> {
  return new Map([["README.md", rendreIndex()], ...EXIGENCES.map((e) => [`${e.id}.md`, rendreFiche(e.id)] as const)]);
}
