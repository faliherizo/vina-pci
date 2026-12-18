/** Thème de l'affichage : les deux palettes de l'interface (ST-78). */
export type Theme = "clair" | "sombre";

/** Préférence de l'utilisateur : suivre l'appareil (défaut), ou imposer un thème (ST-78, règle 1). */
export type PreferenceTheme = "appareil" | Theme;

/** Préférences proposées dans Mon espace, dans l'ordre d'affichage. */
export const PREFERENCES_THEME: readonly PreferenceTheme[] = ["appareil", "clair", "sombre"];
