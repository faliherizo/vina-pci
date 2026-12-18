import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useTheme } from "../../application/cas-utilisation/useApparence";
import { PREFERENCES_THEME, type PreferenceTheme } from "../../domaine/modele/Theme";

/**
 * Mon espace (ST-78, UI-101) : préférences de l'utilisateur sur ce poste. Le thème s'applique dès le choix, sans bouton
 * d'enregistrement ; le message de statut l'annonce (4.1.3).
 */
export function PageMonEspace() {
  const { t } = useTranslation();
  const { preference, choisir } = useTheme();
  const [estEnregistre, setEstEnregistre] = useState(false);
  const changer = (choix: PreferenceTheme) => {
    choisir(choix);
    setEstEnregistre(true);
  };
  return (
    <main>
      <h1>{t("monEspace.titre")}</h1>
      <p>{t("monEspace.explication")}</p>
      <section aria-labelledby="titre-apparence">
        <h2 id="titre-apparence">{t("monEspace.apparence")}</h2>
        <fieldset className="choix-theme">
          <legend>{t("monEspace.theme")}</legend>
          {PREFERENCES_THEME.map((choix) => (
            <div className="option-theme" key={choix}>
              <input type="radio" id={`theme-${choix}`} name="theme" value={choix} checked={preference === choix}
                aria-describedby={`theme-${choix}-aide`} onChange={() => { changer(choix); }} />
              <label htmlFor={`theme-${choix}`}>{t(`monEspace.preference.${choix}`)}</label>
              <p id={`theme-${choix}-aide`} className="aide-option">{t(`monEspace.aidePreference.${choix}`)}</p>
            </div>
          ))}
        </fieldset>
        <p role="status">{estEnregistre ? t("monEspace.enregistre") : ""}</p>
      </section>
    </main>
  );
}
