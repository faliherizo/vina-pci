import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useInstallationsAnalytique, useParametresAnalytique } from "../../application/cas-utilisation/useLecturesAnalytique";
import { SectionCourbe } from "../composant/SectionCourbe";
import { SectionTaux } from "../composant/SectionTaux";

/** Rapports et analyses (UI-11, ST-08) : taux d'un indicateur avec sa définition, courbe épidémique et ventilation. */
export function PageRapports() {
  const { t } = useTranslation();
  const installations = useInstallationsAnalytique().data ?? [];
  const parametres = useParametresAnalytique();
  return (
    <main>
      <h1>{t("analytique.rapports.titre")}</h1>
      <p>{t("analytique.rapports.explication")}</p>
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      <SectionTaux installations={installations} />
      {parametres.data !== undefined && <SectionCourbe installations={installations} parametres={parametres.data} />}
    </main>
  );
}
