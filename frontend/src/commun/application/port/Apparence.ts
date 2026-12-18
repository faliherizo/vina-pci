import type { PreferenceTheme } from "../../domaine/modele/Theme";

/**
 * Apparence de l'interface (ST-78) : préférence de thème du poste, appliquée à l'affichage, et réglage de l'appareil. `abonner`
 * prévient d'un changement de l'une ou de l'autre ; il rend la fonction de désabonnement.
 */
export interface Apparence {
  preference(): PreferenceTheme;
  choisir(preference: PreferenceTheme): void;
  estAppareilSombre(): boolean;
  abonner(ecouteur: () => void): () => void;
}
