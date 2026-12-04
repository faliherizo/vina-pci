import { useTranslation } from "react-i18next";
import type { AvisArret } from "../../domaine/modele/ArretPlanifie";
import { statutAvisArret } from "../../domaine/regle/arrets";

interface Proprietes {
  readonly avis: readonly AvisArret[];
  readonly maintenant: Date;
  readonly onRetirer: (avis: AvisArret) => void;
}

/** Avis d'arrêt de la plateforme (ST-41, UI-78) : période, message, tenants visés, état ; retrait d'un avis à venir ou en cours. */
export function TableauAvisArret({ avis, maintenant, onRetirer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  return (
    <table>
      <caption>{t("plateforme.arrets.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("plateforme.arrets.colonne.debut")}</th>
          <th scope="col">{t("plateforme.arrets.colonne.fin")}</th>
          <th scope="col">{t("plateforme.arrets.colonne.message")}</th>
          <th scope="col">{t("plateforme.arrets.colonne.cibles")}</th>
          <th scope="col">{t("plateforme.arrets.colonne.statut")}</th>
          <th scope="col">{t("plateforme.arrets.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {avis.map((un) => {
          const statut = statutAvisArret(un, maintenant);
          const debut = moment.format(new Date(un.debut));
          return (
            <tr key={un.id}>
              <td>{debut}</td><td>{moment.format(new Date(un.fin))}</td><td>{un.messageFr}</td>
              <td>{un.tousLesLocataires ? t("plateforme.arrets.tous") : t("plateforme.arrets.nombreTenants", { count: un.locataires.length })}</td>
              <td>{t(`plateforme.arrets.statut.${statut}`)}</td>
              <td>{(statut === "A_VENIR" || statut === "EN_COURS") && (
                <button type="button" onClick={() => { onRetirer(un); }} aria-label={t("plateforme.arrets.retirerNomme", { debut })}>
                  {t("plateforme.arrets.retirer")}</button>)}</td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
