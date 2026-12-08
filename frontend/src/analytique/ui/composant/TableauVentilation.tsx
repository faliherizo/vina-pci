import { useTranslation } from "react-i18next";
import type { InstallationAnalytique, VentilationCourbe } from "../../domaine/modele/Analytique";
import { libelleInstallation } from "../../domaine/regle/libelleAnalytique";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

interface Proprietes {
  readonly ventilation: readonly VentilationCourbe[];
  readonly installations: readonly InstallationAnalytique[];
}

/** Cas par installation de la portée (EF-007), du plus grand nombre au plus petit ; cas sans installation non ventilés. */
export function TableauVentilation({ ventilation, installations }: Proprietes) {
  const { t } = useTranslation();
  const pages = useListePaginee(ventilation, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("analytique.courbe.ventilation")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("analytique.champ.installation")}</th>
            <th scope="col">{t("analytique.courbe.cas")}</th>
          </tr>
        </thead>
        <tbody>
          {ventilation.length === 0 && <tr><td colSpan={2}>{t("analytique.courbe.aucunCas")}</td></tr>}
          {pages.visibles.map((ligne) => (
            <tr key={ligne.installationId}>
              <td>{libelleInstallation(installations, ligne.installationId)}</td>
              <td>{ligne.cas}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("analytique.courbe.ventilation")} liste={pages} />
    </>
  );
}
