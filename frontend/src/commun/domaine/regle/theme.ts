import { PREFERENCES_THEME, type PreferenceTheme, type Theme } from "../modele/Theme";

/** Valeur lue d'un stockage : seule une préférence connue est retenue, toute autre vaut « appareil ». */
export function preferenceLue(valeur: string | null): PreferenceTheme {
  return PREFERENCES_THEME.find((preference) => preference === valeur) ?? "appareil";
}

/** Thème affiché : celui imposé, à défaut celui de l'appareil. */
export function themeAffiche(preference: PreferenceTheme, appareilSombre: boolean): Theme {
  if (preference !== "appareil") return preference;
  return appareilSombre ? "sombre" : "clair";
}

/** Thème proposé par le bouton de l'en-tête : l'autre que celui affiché (ST-78, règle 2). */
export function themeOppose(theme: Theme): Theme {
  return theme === "clair" ? "sombre" : "clair";
}
