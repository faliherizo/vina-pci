import { useTranslation } from "react-i18next";
import { Indicateur } from "../../../commun/ui/composant/Indicateurs";
import { useAlertes } from "../../application/cas-utilisation/useLecturesAlerte";

/** Alertes porteurs à accuser dans la portée (UI-01, UI-07). */
export function IndicateurAlertesATraiter() {
  const { t } = useTranslation();
  const alertes = useAlertes(1, true);
  return <Indicateur libelle={t("alerte.indicateur.aTraiter")} valeur={alertes.isError ? null : alertes.data?.total}
    precision={t("alerte.indicateur.aTraiterPrecision")} />;
}

/** Alertes émises dans la portée, accusées comprises (UI-07). */
export function IndicateurAlertesEmises() {
  const { t } = useTranslation();
  const alertes = useAlertes(1, false);
  return <Indicateur libelle={t("alerte.indicateur.emises")} valeur={alertes.isError ? null : alertes.data?.total}
    precision={t("alerte.indicateur.emisesPrecision")} />;
}
