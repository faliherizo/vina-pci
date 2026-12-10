import { toPng } from "html-to-image";
import type { CaptureEcran } from "../../application/port/CaptureEcran";
import type { Capture } from "../../domaine/modele/Billet";

/** Éléments jamais capturés : une saisie peut contenir un renseignement de santé (ADR 0060), une modale n'est pas l'écran. */
const EXCLUS = new Set(["INPUT", "TEXTAREA", "SELECT", "DIALOG"]);

export function estCapturable(noeud: Node): boolean {
  return !(noeud instanceof Element && EXCLUS.has(noeud.tagName));
}

/** Rendu de l'écran courant en PNG par `html-to-image` (ADR 0060), le préfixe `data:` retiré. */
export class CaptureEcranNavigateur implements CaptureEcran {
  /** `page` : le document dont le corps est rendu au moment de la capture. */
  constructor(private readonly page: Document, private readonly rendre: typeof toPng = toPng) {}

  async capturer(): Promise<Capture> {
    const adresse = await this.rendre(this.page.body, { filter: estCapturable, pixelRatio: 1 });
    return { base64: adresse.slice(adresse.indexOf(",") + 1), type: "image/png" };
  }
}
