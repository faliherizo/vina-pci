import { useTranslation } from "react-i18next";
import { useTheme } from "../../application/cas-utilisation/useApparence";
import { themeOppose } from "../../domaine/regle/theme";

/**
 * Bascule du bandeau (ST-78, règle 2) : passe au thème opposé à celui affiché et l'enregistre. Le libellé dit l'action ; le nom
 * accessible commence par le texte visible (2.5.3).
 */
export function BoutonTheme() {
  const { t } = useTranslation();
  const { theme, basculer } = useTheme();
  const propose = themeOppose(theme);
  return (
    <button type="button" className="bouton-theme" onClick={basculer} aria-label={t(`apparence.bascule.${propose}`)}>
      <span className={`icone-theme icone-theme-${propose}`} aria-hidden="true" />
      {t(`apparence.bouton.${propose}`)}
    </button>
  );
}
