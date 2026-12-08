import AxeBuilder from "@axe-core/playwright";
import { expect, type Page } from "./session";

const CIBLE_MINIMALE = 44;
/** Écart minimal entre un bouton et une boîte voisine (ST-60) : en deçà, le bouton paraît collé à la carte, au tableau ou au champ. */
const ECART_MINIMAL = 4;
const BOITES = ["section", "figure", "table", "fieldset", "input", "select", "textarea", "button", "nav"]
  .flatMap((boite) => [`main ${boite}`, `dialog[open] ${boite}`]).join(", ");

/** Boutons à moins de `ecart` px d'une boîte du même plan qui n'est ni leur ancêtre ni leur descendante : collés ou superposés. */
function boutonsCollants(page: Page): Promise<readonly string[]> {
  return page.evaluate(({ selecteur, ecart }) => {
    const visible = (element: Element) => {
      const cadre = element.getBoundingClientRect();
      return cadre.width > 0 && cadre.height > 0 && getComputedStyle(element).visibility !== "hidden";
    };
    const decrire = (element: Element) => `${element.tagName.toLowerCase()} « ${element.textContent.trim().slice(0, 40)} »`;
    const boites = [...document.querySelectorAll(selecteur)].filter(visible);
    return boites.filter((element) => element.tagName === "BUTTON").flatMap((bouton) => {
      const a = bouton.getBoundingClientRect();
      // Une boîte de dialogue recouvre la page par construction : seuls les éléments d'un même plan se comparent.
      const plan = bouton.closest("dialog");
      const ecartAvec = (autre: Element) => {
        const b = autre.getBoundingClientRect();
        return Math.round(Math.max(b.left - a.right, a.left - b.right, b.top - a.bottom, a.top - b.bottom));
      };
      return boites.filter((autre) => autre !== bouton && !autre.contains(bouton) && !bouton.contains(autre)
        && autre.closest("dialog") === plan && ecartAvec(autre) < ecart)
        .map((autre) => `${decrire(bouton)} ↔ ${decrire(autre)} : ${String(ecartAvec(autre))} px`);
    });
  }, { selecteur: BOITES, ecart: ECART_MINIMAL });
}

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
  expect(await boutonsCollants(page)).toEqual([]);
  // Un tableau rendu focalisable parce qu'il défile (téléphone) doit porter un nom (4.1.2) : axe ne le vérifie pas.
  for (const tableau of await page.locator("table[tabindex]").all()) await expect(tableau).toHaveAccessibleName(/\S/);
}
