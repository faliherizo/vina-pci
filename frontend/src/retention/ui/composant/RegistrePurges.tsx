import { useTranslation } from "react-i18next";
import type { PurgeConsignee } from "../../domaine/modele/Retention";

interface Proprietes {
  readonly purges: readonly PurgeConsignee[];
}

/** Purges consignées, de la plus récente à la plus ancienne : catégorie, date limite et nombre de lignes détruites. */
export function RegistrePurges({ purges }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "medium" });
  const jour = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short" });
  return (
    <table>
      <caption>{t("retention.registre.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("retention.registre.executeeLe")}</th>
          <th scope="col">{t("retention.registre.categorie")}</th>
          <th scope="col">{t("retention.registre.avant")}</th>
          <th scope="col">{t("retention.registre.detruites")}</th>
        </tr>
      </thead>
      <tbody>
        {purges.map((purge) => (
          <tr key={purge.id}>
            <td>{moment.format(new Date(purge.executeeLe))}</td>
            <td>{t(`retention.categorie.${purge.categorie}`)}</td>
            <td>{jour.format(new Date(purge.avant))}</td>
            <td>{purge.detruites}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
