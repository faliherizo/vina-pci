import { useTranslation } from "react-i18next";
import type { PointAccesOdbc } from "../../domaine/modele/CompteOdbc";

/** Paramètres à saisir dans le pilote ODBC, communs à tous les comptes du tenant (ST-74, CA-4). */
export function PointAccesOdbcDetails({ pointAcces }: { readonly pointAcces: PointAccesOdbc }) {
  const { t } = useTranslation();
  return (
    <dl>
      <dt>{t("comptesOdbc.point.hote")}</dt><dd>{pointAcces.hote}</dd>
      <dt>{t("comptesOdbc.point.port")}</dt><dd>{pointAcces.port}</dd>
      <dt>{t("comptesOdbc.point.base")}</dt><dd>{pointAcces.base}</dd>
      <dt>{t("comptesOdbc.point.schema")}</dt><dd>{pointAcces.schema}</dd>
    </dl>
  );
}
