import { useTranslation } from "react-i18next";
import { Indicateur } from "../../../commun/ui/composant/Indicateurs";
import { useEclosions, useSignaux } from "../../application/cas-utilisation/useLecturesEclosion";

/** Éclosions ouvertes dans la portée (UI-01, UI-08). */
export function IndicateurEclosionsOuvertes() {
  const { t } = useTranslation();
  const eclosions = useEclosions(1, true);
  return <Indicateur libelle={t("eclosion.indicateur.ouvertes")} valeur={eclosions.isError ? null : eclosions.data?.total}
    precision={t("eclosion.indicateur.ouvertesPrecision")} />;
}

/** Regroupements à investiguer (CA-1). */
export function IndicateurSignaux() {
  const { t } = useTranslation();
  const signaux = useSignaux();
  return <Indicateur libelle={t("eclosion.indicateur.signaux")} valeur={signaux.isError ? null : signaux.data?.length}
    precision={t("eclosion.indicateur.signauxPrecision")} />;
}

/** Éclosions du registre, clôturées comprises (UI-08). */
export function IndicateurEclosionsRegistre() {
  const { t } = useTranslation();
  const eclosions = useEclosions(1, false);
  return <Indicateur libelle={t("eclosion.indicateur.registre")} valeur={eclosions.isError ? null : eclosions.data?.total}
    precision={t("eclosion.indicateur.registrePrecision")} />;
}
