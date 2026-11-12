import { useTranslation } from "react-i18next";
import { Indicateur } from "../../../commun/ui/composant/Indicateurs";
import { usePageCas } from "../../application/cas-utilisation/useLecturesSurveillance";

/** Cas de surveillance suivis dans la portée (UI-01, UI-03). */
export function IndicateurCasSuivis() {
  const { t } = useTranslation();
  const cas = usePageCas(1, null);
  return <Indicateur libelle={t("surveillance.indicateur.cas")} valeur={cas.isError ? null : cas.data?.total}
    precision={t("surveillance.indicateur.casPrecision")} />;
}
