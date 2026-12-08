/**
 * Mesure, dans le navigateur, des éléments visibles collés (écart < `ecart` px) ou superposés (ST-60, ST-61), dans un même plan (la
 * page, ou une même boîte de dialogue ouverte) :
 * 1. une commande (bouton, case, bouton radio, champ, liste, lien en bloc, résumé) et tout autre élément visible — boîte, commande,
 *    image ou texte, y compris le texte de son propre libellé — qui n'est ni son ancêtre ni son descendant. Une commande sans cadre
 *    (lien, résumé) se mesure par son texte : sa cible de 44 px est invisible ;
 * 2. une commande et le bord intérieur du conteneur visible (cadre complet ou fond) qui l'entoure ;
 * 3. deux boîtes visibles (cadre complet, fond ou image) voisines ; les cellules d'un tableau, contiguës par construction, sont exclues.
 * Les fonctions sont injectées dans la page par leur texte (`page.evaluate` n'emporte pas les fonctions voisines) : chacune ne dépend
 * que des autres fonctions de ce module et du DOM.
 */

interface Texte { readonly proprietaire: Element; readonly cadre: DOMRect; readonly texte: string }
interface Cadre { readonly left: number; readonly right: number; readonly top: number; readonly bottom: number }

function interneTableau(element: Element): boolean {
  return getComputedStyle(element).display.startsWith("table-");
}

function visible(element: Element): boolean {
  const cadre = element.getBoundingClientRect();
  return cadre.width > 0 && cadre.height > 0
    && element.checkVisibility({ contentVisibilityAuto: true, opacityProperty: true, visibilityProperty: true });
}

/** Couleur calculée non transparente. Chromium rend les couleurs calculées en `rgb()`/`rgba()` : une notation `oklch()` ou
 * `color-mix()` à alpha nul, absente des styles, serait prise pour opaque. */
function opaque(couleur: string): boolean {
  return couleur !== "transparent" && !/rgba\(.*,\s*0\)$/u.test(couleur);
}

/** Cadre complet : une bordure visible sur les quatre côtés. Un filet d'un seul côté (séparateur, liseré) ne délimite pas une boîte. */
function borde(style: CSSStyleDeclaration): boolean {
  return ["top", "right", "bottom", "left"].every((cote) => parseFloat(style.getPropertyValue(`border-${cote}-width`)) > 0
    && style.getPropertyValue(`border-${cote}-style`) !== "none" && opaque(style.getPropertyValue(`border-${cote}-color`)));
}

function encadre(element: Element): boolean {
  if (interneTableau(element)) return false;
  const style = getComputedStyle(element);
  return borde(style) || opaque(style.backgroundColor) || ["IMG", "svg", "VIDEO", "CANVAS"].includes(element.tagName);
}

/** Ce que l'œil voit d'une commande : sa boîte si elle est encadrée (bouton, champ), sinon son seul texte (lien, résumé sans cadre). */
function etendue(element: Element): DOMRect {
  if (encadre(element) || element.matches("input, select, textarea")) return element.getBoundingClientRect();
  const plage = document.createRange();
  plage.selectNodeContents(element);
  const cadre = plage.getBoundingClientRect();
  return cadre.width > 0 ? cadre : element.getBoundingClientRect();
}

function estCommande(element: Element): boolean {
  return element.matches("button, input:not([type='hidden']), select, textarea, summary, [role='button']")
    || (element.tagName === "A" && getComputedStyle(element).display !== "inline");
}

function nom(element: Element): string {
  return `${element.tagName.toLowerCase()} « ${(element.getAttribute("aria-label") ?? element.textContent).trim().slice(0, 40)} »`;
}

function distance(a: Cadre, b: Cadre): number {
  return Math.round(Math.max(b.left - a.right, a.left - b.right, b.top - a.bottom, a.top - b.bottom));
}

function lies(a: Element, b: Element): boolean {
  return a === b || a.contains(b) || b.contains(a);
}

function textesDe(elements: readonly Element[]): readonly Texte[] {
  return elements.flatMap((element) => [...element.childNodes]
    .filter((noeud) => noeud.nodeType === Node.TEXT_NODE && (noeud.textContent ?? "").trim() !== "")
    .map((noeud) => {
      const plage = document.createRange();
      plage.selectNodeContents(noeud);
      return { proprietaire: element, cadre: plage.getBoundingClientRect(), texte: (noeud.textContent ?? "").trim().slice(0, 40) };
    })
    .filter((texte) => texte.cadre.width > 0 && texte.cadre.height > 0));
}

function paire(a: string, b: string, ecart: number): string {
  return `${[a, b].sort().join(" ↔ ")} : ${String(ecart)} px`;
}

/** Plus proche ancêtre encadré de la commande dans le plan, et la marge entre la commande et son bord intérieur. */
function margeDansConteneur(commande: Element, racine: Element, ecart: number): string | null {
  let parent = commande.parentElement;
  while (parent !== null && parent !== racine && !encadre(parent)) parent = parent.parentElement;
  if (parent === null || parent === racine || commande.closest("td, th") !== null) return null;
  const style = getComputedStyle(parent);
  const exterieur = parent.getBoundingClientRect();
  const cadre = etendue(commande);
  const marge = Math.round(Math.min(cadre.left - exterieur.left - parseFloat(style.borderLeftWidth),
    exterieur.right - parseFloat(style.borderRightWidth) - cadre.right, cadre.top - exterieur.top - parseFloat(style.borderTopWidth),
    exterieur.bottom - parseFloat(style.borderBottomWidth) - cadre.bottom));
  return marge < ecart ? `${nom(commande)} touche le bord de ${nom(parent)} : ${String(marge)} px` : null;
}

function constatsCommande(commande: Element, voisins: readonly Element[], textes: readonly Texte[], ecart: number): readonly string[] {
  const cadre = etendue(commande);
  const elements = voisins.filter((autre) => !lies(commande, autre))
    .map((autre) => ({ libelle: nom(autre), d: distance(cadre, estCommande(autre) ? etendue(autre) : autre.getBoundingClientRect()) }));
  const ecrits = textes.filter((texte) => !commande.contains(texte.proprietaire))
    .map((texte) => ({ libelle: `texte « ${texte.texte} »`, d: distance(cadre, texte.cadre) }));
  return [...elements, ...ecrits].filter((voisin) => voisin.d < ecart).map((voisin) => paire(nom(commande), voisin.libelle, voisin.d));
}

function constatsBoites(boites: readonly Element[], ecart: number): readonly string[] {
  return boites.flatMap((boite, rang) => boites.slice(rang + 1).filter((autre) => !lies(boite, autre))
    .map((autre) => ({ autre, d: distance(boite.getBoundingClientRect(), autre.getBoundingClientRect()) }))
    .filter((voisin) => voisin.d < ecart).map((voisin) => paire(nom(boite), nom(voisin.autre), voisin.d)));
}

function collisionsDuPlan(racine: Element, ecart: number): readonly string[] {
  const plan = (element: Element) => element.closest("dialog[open]") ?? document.querySelector("main");
  const elements = [...racine.querySelectorAll("*")].filter((element) => plan(element) === racine && visible(element));
  const commandes = elements.filter(estCommande);
  const boites = elements.filter((element) => encadre(element) && !estCommande(element));
  const textes = textesDe(elements);
  return [
    ...commandes.flatMap((commande) => constatsCommande(commande, [...commandes, ...boites], textes, ecart)),
    ...commandes.map((commande) => margeDansConteneur(commande, racine, ecart)).filter((constat) => constat !== null),
    ...constatsBoites(boites, ecart),
  ];
}

function mesurerCollisions(ecart: number): readonly string[] {
  const racines = [document.querySelector("main"), ...document.querySelectorAll("dialog[open]")].filter((racine) => racine !== null);
  if (racines.length === 0) return ["aucun plan mesuré : ni <main> ni boîte de dialogue ouverte"];
  return [...new Set(racines.flatMap((racine) => collisionsDuPlan(racine, ecart)))];
}

const FONCTIONS = [interneTableau, visible, opaque, borde, encadre, etendue, estCommande, nom, distance, lies, textesDe, paire, margeDansConteneur,
  constatsCommande, constatsBoites, collisionsDuPlan, mesurerCollisions];

/** Script à évaluer dans la page : les fonctions de la mesure, puis son appel. */
export function scriptCollisions(ecart: number): string {
  return `(() => { ${FONCTIONS.map(String).join("\n")}\nreturn mesurerCollisions(${String(ecart)}); })()`;
}
