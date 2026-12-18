import type { Apparence } from "../commun/application/port/Apparence";
import type { PreferenceTheme } from "../commun/domaine/modele/Theme";

/** Doublure du port Apparence : préférence et réglage de l'appareil tenus en mémoire, l'appareil se change par `changerAppareil`. */
export class ApparenceMemoire implements Apparence {
  private readonly ecouteurs = new Set<() => void>();

  constructor(private choix: PreferenceTheme = "appareil", private appareilSombre = false) {}

  preference(): PreferenceTheme {
    return this.choix;
  }

  choisir(preference: PreferenceTheme): void {
    this.choix = preference;
    this.prevenir();
  }

  estAppareilSombre(): boolean {
    return this.appareilSombre;
  }

  abonner(ecouteur: () => void): () => void {
    this.ecouteurs.add(ecouteur);
    return () => { this.ecouteurs.delete(ecouteur); };
  }

  changerAppareil(sombre: boolean): void {
    this.appareilSombre = sombre;
    this.prevenir();
  }

  private prevenir(): void {
    this.ecouteurs.forEach((ecouteur) => { ecouteur(); });
  }
}
