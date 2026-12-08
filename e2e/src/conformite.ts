import AxeBuilder from "@axe-core/playwright";
import { scriptCollisions } from "./collisions";
import { expect, type Page } from "./session";

const CIBLE_MINIMALE = 44;
/** Écart minimal entre deux éléments visibles (ST-60, ST-61) : en deçà, ils paraissent collés l'un à l'autre. */
const ECART_MINIMAL = 4;

/**
 * Exigences permanentes d'interface (CLAUDE.md, normes §7) sur l'état courant de la page : WCAG 2.2 AA (axe-core), aucun
 * défilement horizontal, cibles interactives visibles d'au moins 44 px de haut.
 */
export async function verifierConformite(page: Page): Promise<void> {
  const analyse = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21aa", "wcag22aa"]).analyze();
  // Repères distincts (bonne pratique axe, hors étiquettes WCAG) : deux navigations « Pagination » d'un écran se confondraient (ST-59).
  const reperes = await new AxeBuilder({ page }).withRules(["landmark-unique"]).analyze();
  expect([...analyse.violations, ...reperes.violations].map((violation) => `${violation.id} : ${violation.help}`)).toEqual([]);
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true);
  const petites = await page.locator("button:visible, a:visible, input:visible, textarea:visible, select:visible")
    .evaluateAll((elements, minimum) => elements.filter((element) => element.getBoundingClientRect().height < minimum)
      .map((element) => element.outerHTML.slice(0, 80)), CIBLE_MINIMALE);
  expect(petites).toEqual([]);
  expect(await page.evaluate<readonly string[]>(scriptCollisions(ECART_MINIMAL))).toEqual([]);
  // Un tableau rendu focalisable parce qu'il défile (téléphone) doit porter un nom (4.1.2) : axe ne le vérifie pas.
  for (const tableau of await page.locator("table[tabindex]").all()) await expect(tableau).toHaveAccessibleName(/\S/);
}
