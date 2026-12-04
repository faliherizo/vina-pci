import { useTranslation } from "react-i18next";
import { useEstOperateurPlateforme } from "../../../commun/ui/composant/useEstOperateurPlateforme";
import { useArretsEnVigueur } from "../../application/cas-utilisation/useArretsPlanifies";
import { messageDansLaLangue } from "../../domaine/regle/arrets";

/**
 * Bandeau d'arrêt planifié (ST-41, UI-79) : sous l'en-tête de chaque écran d'une session de tenant, dans le flux (aucun élément
 * fixe), de la publication de l'avis jusqu'à la fin de l'arrêt. Message dans la langue de l'interface. Rien pour la console.
 */
export function BandeauArret() {
  const { t, i18n } = useTranslation();
  const estTenant = !useEstOperateurPlateforme();
  const arrets = useArretsEnVigueur(estTenant);
  if (!estTenant || arrets.data === undefined || arrets.data.length === 0) return null;
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "full", timeStyle: "short" });
  return (
    <section className="bandeau-arret" aria-label={t("arrets.bandeau.libelle")}>
      <ul>
        {arrets.data.map((arret) => (
          <li key={arret.id}>
            <p><strong>{t("arrets.bandeau.periode", { debut: moment.format(new Date(arret.debut)), fin: moment.format(new Date(arret.fin)) })}</strong></p>
            <p>{messageDansLaLangue(arret, i18n.language)}</p>
          </li>
        ))}
      </ul>
    </section>
  );
}
