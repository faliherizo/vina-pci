import type { Locator, Page } from "@playwright/test";

/**
 * Tournage de la vidéo de présentation (`PCI_E2E_PRESENTATION=1`) : les scénarios de la section A rejoués à vitesse humaine.
 * Curseur visible et marque de clic, saisie lettre à lettre, pause sur le résultat final. Sans effet hors de ce mode.
 */
export const PRESENTATION = process.env["PCI_E2E_PRESENTATION"] === "1";
const FRAPPE_MS = 45;
const PAUSE_FINALE_MS = 2_500;
const SAISIES_DIRECTES = new Set(["date", "datetime-local", "time", "month", "week", "number", "color", "range", "file"]);

/** Curseur dessiné dans la page : la vidéo de Playwright ne montre pas celui du système. */
function curseurVisible(): void {
  const poser = () => {
    const curseur = document.createElement("div");
    curseur.setAttribute("aria-hidden", "true");
    curseur.style.cssText = "position:fixed;left:0;top:0;width:22px;height:22px;margin:-11px 0 0 -11px;border-radius:50%;"
      + "background:rgba(220,38,38,.35);border:2px solid #dc2626;pointer-events:none;z-index:2147483647;"
      + "transition:transform .15s ease-out;";
    document.documentElement.append(curseur);
    addEventListener("mousemove", (evenement) => { curseur.style.left = `${String(evenement.clientX)}px`; curseur.style.top = `${String(evenement.clientY)}px`; },
      { capture: true, passive: true });
    addEventListener("mousedown", () => { curseur.style.transform = "scale(1.8)"; }, { capture: true, passive: true });
    addEventListener("mouseup", () => { curseur.style.transform = "scale(1)"; }, { capture: true, passive: true });
  };
  if (document.readyState === "loading") addEventListener("DOMContentLoaded", poser, { once: true });
  else poser();
}

let saisieVisiblePosee = false;

/** `fill` remplacé, pour tout le processus, par une frappe visible ; les champs à sélecteur natif restent remplis d'un coup. */
function saisieVisible(page: Page): void {
  if (saisieVisiblePosee) return;
  saisieVisiblePosee = true;
  const prototype = Object.getPrototypeOf(page.locator("body")) as { fill: Locator["fill"] };
  const remplir = prototype.fill;
  prototype.fill = async function frapper(this: Locator, valeur: string, options?: Parameters<Locator["fill"]>[1]) {
    const type = await this.getAttribute("type", options).catch(() => null);
    if (valeur === "" || SAISIES_DIRECTES.has(type ?? "")) { await remplir.call(this, valeur, options); return; }
    await remplir.call(this, "", options);
    await this.pressSequentially(valeur, { delay: FRAPPE_MS });
  };
}

/** Prépare la page du tournage avant le test. */
export async function preparerPresentation(page: Page): Promise<void> {
  if (!PRESENTATION) return;
  saisieVisible(page);
  await page.addInitScript(curseurVisible);
}

/** Amène à l'écran le dernier résultat de la page (tableau, figure, statut, alerte), que les assertions ne font pas défiler. */
function montrerLeResultat(): void {
  const resultats = [...document.querySelectorAll("main table, main figure, main svg, main [role='status'], main [role='alert']")]
    .filter((element) => element.textContent.trim().length > 0 || element.tagName.toLowerCase() === "svg");
  resultats.at(-1)?.scrollIntoView({ block: "center", behavior: "smooth" });
}

/** Montre le résultat final et le laisse à l'écran avant la fin de la vidéo. */
export async function conclurePresentation(page: Page): Promise<void> {
  if (!PRESENTATION || page.isClosed()) return;
  await page.evaluate(montrerLeResultat).catch(() => undefined);
  await new Promise((resolve) => { setTimeout(resolve, PAUSE_FINALE_MS); });
}
