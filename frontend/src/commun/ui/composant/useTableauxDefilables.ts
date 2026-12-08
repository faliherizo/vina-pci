import { useEffect, useId, type RefObject } from "react";

/**
 * Sur un téléphone, un tableau plus large que l'écran défile dans son propre cadre (styles.css). Un cadre défilant doit être
 * atteignable au clavier (2.1.1, règle axe « scrollable-region-focusable ») et, focalisable, porter un nom (4.1.2) : le tableau qui
 * déborde reçoit le focus séquentiel et, sans légende ni nom, prend celui du titre de sa section ; il perd le focus dès qu'il tient
 * dans la largeur. Un seul point pour tous les tableaux de la zone de contenu, présents et à venir. Un tableau déjà placé dans une
 * région défilante nommée (`.defilement-horizontal`, ST-27) est laissé à celle-ci : un seul arrêt de tabulation.
 */
export function useTableauxDefilables(zone: RefObject<HTMLElement | null>): void {
  const prefixe = useId();
  useEffect(() => {
    const element = zone.current;
    if (element === null) return undefined;
    const identifiants = { suivant: 0, prochain: () => `${prefixe}titre-${String(identifiants.suivant++)}` };
    const ajuster = (): void => {
      element.querySelectorAll("table").forEach((tableau) => { rendreAtteignable(tableau, identifiants.prochain); });
    };
    // Seuls les ajouts et retraits de nœuds sont observés : les attributs posés ici ne relancent pas l'observation.
    const observation = new MutationObserver(ajuster);
    observation.observe(element, { childList: true, subtree: true });
    window.addEventListener("resize", ajuster);
    ajuster();
    return () => {
      observation.disconnect();
      window.removeEventListener("resize", ajuster);
    };
  }, [zone, prefixe]);
}

/** Focalisable et nommé si son contenu dépasse sa largeur, sinon retiré de l'ordre de tabulation. */
export function rendreAtteignable(tableau: HTMLTableElement, identifiant: () => string): void {
  if (tableau.closest("[role='region']") !== null) return;
  if (tableau.scrollWidth <= tableau.clientWidth) {
    tableau.removeAttribute("tabindex");
    return;
  }
  tableau.setAttribute("tabindex", "0");
  nommer(tableau, identifiant);
}

/**
 * Sans légende ni nom explicite, le tableau est nommé par le titre de sa section (h2 ou h3) ou, posé à même la page, par le titre de
 * celle-ci (h1) ; le titre reçoit au besoin un identifiant.
 */
function nommer(tableau: HTMLTableElement, identifiant: () => string): void {
  if (tableau.caption !== null || tableau.hasAttribute("aria-label") || tableau.hasAttribute("aria-labelledby")) return;
  const titre = tableau.closest("section")?.querySelector("h2, h3") ?? tableau.closest("main")?.querySelector("h1");
  if (titre === null || titre === undefined) return;
  if (titre.id === "") titre.id = identifiant();
  tableau.setAttribute("aria-labelledby", titre.id);
}
