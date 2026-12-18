import type { Apparence } from "../../application/port/Apparence";
import type { PreferenceTheme } from "../../domaine/modele/Theme";
import { preferenceLue } from "../../domaine/regle/theme";

/** Clé du stockage local : une préférence d'affichage du poste, sans renseignement personnel (ST-78, règle 4). */
export const CLE_THEME = "pci.apparence.theme";
const REQUETE_SOMBRE = "(prefers-color-scheme: dark)";

/**
 * Préférence gardée dans le stockage local et posée sur l'attribut `data-theme` de la racine du document, que la feuille de style
 * lit ; « appareil » retire l'attribut et laisse jouer `prefers-color-scheme`. Appliquée dès la construction, avant le premier rendu.
 */
export class ApparenceNavigateur implements Apparence {
  private readonly ecouteurs = new Set<() => void>();
  private readonly media: MediaQueryList | null;

  constructor(private readonly stockage: Storage, private readonly racine: HTMLElement,
    media: ((requete: string) => MediaQueryList) | undefined) {
    this.media = media === undefined ? null : media(REQUETE_SOMBRE);
    this.appliquer(this.preference());
  }

  preference(): PreferenceTheme {
    return preferenceLue(this.stockage.getItem(CLE_THEME));
  }

  choisir(preference: PreferenceTheme): void {
    if (preference === "appareil") this.stockage.removeItem(CLE_THEME);
    else this.stockage.setItem(CLE_THEME, preference);
    this.appliquer(preference);
    this.ecouteurs.forEach((ecouteur) => { ecouteur(); });
  }

  estAppareilSombre(): boolean {
    return this.media?.matches === true;
  }

  abonner(ecouteur: () => void): () => void {
    this.ecouteurs.add(ecouteur);
    this.media?.addEventListener("change", ecouteur);
    return () => {
      this.ecouteurs.delete(ecouteur);
      this.media?.removeEventListener("change", ecouteur);
    };
  }

  private appliquer(preference: PreferenceTheme): void {
    if (preference === "appareil") delete this.racine.dataset["theme"];
    else this.racine.dataset["theme"] = preference;
  }
}
