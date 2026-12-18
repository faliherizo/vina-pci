import { createContext, useContext, useSyncExternalStore } from "react";
import type { PreferenceTheme, Theme } from "../../domaine/modele/Theme";
import { themeAffiche, themeOppose } from "../../domaine/regle/theme";
import type { Apparence } from "../port/Apparence";

export const ContexteApparence = createContext<Apparence | null>(null);

/** État observé du thème : préférence, thème affiché, et les deux gestes de l'utilisateur. */
export interface EtatTheme {
  readonly preference: PreferenceTheme;
  readonly theme: Theme;
  readonly choisir: (preference: PreferenceTheme) => void;
  readonly basculer: () => void;
}

/** Thème courant, avec un nouveau rendu à chaque changement de préférence ou de réglage de l'appareil (ST-78). */
export function useTheme(): EtatTheme {
  const apparence = useContext(ContexteApparence);
  if (apparence === null) throw new Error("ContexteApparence absent : composer l'application avec ses fournisseurs.");
  const instantane = useSyncExternalStore((ecouteur) => apparence.abonner(ecouteur),
    () => `${apparence.preference()}|${String(apparence.estAppareilSombre())}`);
  const [preference, appareilSombre] = instantane.split("|") as [PreferenceTheme, string];
  const theme = themeAffiche(preference, appareilSombre === "true");
  return {
    preference,
    theme,
    choisir: (choix) => { apparence.choisir(choix); },
    basculer: () => { apparence.choisir(themeOppose(theme)); },
  };
}
