import { describe, expect, it } from "vitest";

/** Sources des composants d'interface, lues comme texte : la règle porte sur ce que le code écrit, pas sur un rendu. */
const SOURCES = import.meta.glob<string>(["../**/ui/**/*.tsx", "!../**/*.test.tsx"], { query: "?raw", import: "default", eager: true });

const TABLEAU = /<table[\s>]/g;
/** Navigation rendue : découpage client de dix lignes (normes, ST-58) ou pages d'une réponse serveur. Une navigation par tableau. */
const NAVIGATION = /<(?:Pagination|PaginationSiLongue|NavigationListe)\b/g;
const IMPORTATION = /from "(\.{1,2}\/[^"]+)"/g;

function compter(source: string, motif: RegExp): number {
  return source.match(motif)?.length ?? 0;
}

/** Chemin d'un module importé, résolu depuis le fichier qui l'importe (`a/b/C.tsx` + `../d/E` → `a/d/E.tsx`). */
function resoudre(depuis: string, specificateur: string): string {
  const segments = depuis.split("/").slice(0, -1);
  for (const segment of specificateur.split("/")) {
    if (segment === "..") segments.pop();
    else if (segment !== ".") segments.push(segment);
  }
  return `${segments.join("/")}.tsx`;
}

function importes(sources: Readonly<Record<string, string>>, chemin: string): readonly string[] {
  return [...(sources[chemin] ?? "").matchAll(IMPORTATION)].map((trouve) => resoudre(chemin, trouve[1] ?? ""));
}

/** Tableaux qu'un fichier laisse à paginer à ses parents : ceux qui n'ont pas leur propre navigation. */
function delegues(source: string): number {
  return Math.max(0, compter(source, TABLEAU) - compter(source, NAVIGATION));
}

/**
 * Un fichier est en défaut s'il délègue un tableau sans avoir de parent, ou s'il n'a pas une navigation pour chacun de ses propres tableaux
 * paginés et chacun des tableaux que lui délèguent ses enfants.
 */
function tableauxNonPagines(sources: Readonly<Record<string, string>>): readonly string[] {
  const chemins = Object.keys(sources);
  return chemins.filter((chemin) => {
    const source = sources[chemin] ?? "";
    const parents = chemins.filter((autre) => importes(sources, autre).includes(chemin));
    if (delegues(source) > 0 && parents.length === 0) return true;
    const propres = compter(source, TABLEAU) - delegues(source);
    const demandes = importes(sources, chemin).reduce((somme, enfant) => somme + delegues(sources[enfant] ?? ""), 0);
    return compter(source, NAVIGATION) < propres + demandes;
  });
}

/** Premier argument admis : une variable ou une propriété (`a.b`), éventuellement `?? []`. Une liste construite dans l'appel (`.map`,
 * `Object.entries`, fonction) change d'éléments à chaque rendu : `useListePaginee` la ramènerait sans cesse en page 1, voire bouclerait. */
const LISTE_STABLE = /^[\w$]+(?:\??\.[\w$]+)*(?:\s*\?\?\s*\[\])?$/;

function listesInstables(sources: Readonly<Record<string, string>>): readonly string[] {
  return Object.entries(sources).flatMap(([chemin, source]) => [...source.matchAll(/useListePaginee\(\s*([^,]+?),/g)]
    .map((appel) => (appel[1] ?? "").trim()).filter((argument) => !LISTE_STABLE.test(argument)).map((argument) => `${chemin} : ${argument}`));
}

describe("pagination des tableaux (ST-58)", () => {
  it("pagine chaque tableau de l'interface, lui-même ou par chacun de ses parents", () => {
    // Arrange (sources chargées)

    // Act
    const nonPagines = tableauxNonPagines(SOURCES);

    // Assert
    expect(Object.keys(SOURCES).length).toBeGreaterThan(100);
    expect(nonPagines).toEqual([]);
  });

  it("signale le parent qui affiche la liste entière d'un tableau délégué", () => {
    // Arrange
    const sources = {
      "a/ui/composant/TableauX.tsx": "<table></table>",
      "a/ui/page/PagePaginee.tsx": 'import { TableauX } from "../composant/TableauX";\n<Pagination page={1} />',
      "a/ui/page/PageEntiere.tsx": 'import { TableauX } from "../composant/TableauX";',
    };

    // Act
    const nonPagines = tableauxNonPagines(sources);

    // Assert
    expect(nonPagines).toEqual(["a/ui/page/PageEntiere.tsx"]);
  });

  it("signale un fichier de deux tableaux dont un seul a sa navigation", () => {
    // Arrange
    const sources = { "a/ui/composant/Rapport.tsx": "<table></table><PaginationSiLongue liste={a} />\n<table></table>" };

    // Act
    const nonPagines = tableauxNonPagines(sources);

    // Assert
    expect(nonPagines).toEqual(["a/ui/composant/Rapport.tsx"]);
  });

  it("signale le parent dont la seule navigation sert un autre tableau délégué", () => {
    // Arrange
    const sources = {
      "a/ui/composant/TableauA.tsx": "<table></table>",
      "a/ui/composant/TableauB.tsx": "<table></table>",
      "a/ui/page/Page.tsx": 'import { TableauA } from "../composant/TableauA";\nimport { TableauB } from "../composant/TableauB";\n<Pagination />',
    };

    // Act
    const nonPagines = tableauxNonPagines(sources);

    // Assert
    expect(nonPagines).toEqual(["a/ui/page/Page.tsx"]);
  });

  it("distingue deux composants homonymes de modules différents", () => {
    // Arrange
    const sources = {
      "a/ui/composant/Tableau.tsx": "<table></table>",
      "b/ui/composant/Tableau.tsx": "<table></table>",
      "a/ui/page/Page.tsx": 'import { Tableau } from "../composant/Tableau";\n<Pagination />',
      "b/ui/page/Page.tsx": 'import { Tableau } from "../composant/Tableau";',
    };

    // Act
    const nonPagines = tableauxNonPagines(sources);

    // Assert
    expect(nonPagines).toEqual(["b/ui/page/Page.tsx"]);
  });

  it("ne passe à useListePaginee qu'une liste stable d'un rendu à l'autre (ST-59)", () => {
    // Arrange (sources chargées)

    // Act
    const instables = listesInstables(SOURCES);

    // Assert
    expect(instables).toEqual([]);
  });

  it("refuse une liste construite dans l'appel", () => {
    // Arrange
    const sources = { "a/ui/composant/T.tsx": "useListePaginee(Object.entries(x), SANS_FILTRE);\nuseListePaginee(lignes, SANS_FILTRE);" };

    // Act
    const instables = listesInstables(sources);

    // Assert
    expect(instables).toEqual(["a/ui/composant/T.tsx : Object.entries(x)"]);
  });
});
