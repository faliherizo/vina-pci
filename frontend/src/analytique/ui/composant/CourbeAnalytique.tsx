import { useTranslation } from "react-i18next";
import type { Courbe, InstallationAnalytique } from "../../domaine/modele/Analytique";
import { hauteurRelative } from "../../domaine/regle/libelleAnalytique";
import { TableauVentilation } from "./TableauVentilation";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

interface Proprietes {
  readonly courbe: Courbe;
  readonly installations: readonly InstallationAnalytique[];
}

const HAUTEUR = 100;
const LARGEUR_BARRE = 24;

/**
 * Courbe épidémique d'un programme (CA-4, EF-008) et ventilation par installation (EF-007). Le graphique est décoratif pour les
 * technologies d'assistance, qui lisent le tableau qui le double (WCAG 1.1.1).
 */
export function CourbeAnalytique({ courbe, installations }: Proprietes) {
  const { t } = useTranslation();
  const maximum = Math.max(0, ...courbe.points.map((point) => point.cas));
  const pages = useListePaginee(courbe.points, SANS_FILTRE);
  return (
    <>
      <figure className="courbe">
        <svg viewBox={`0 0 ${String(courbe.points.length * LARGEUR_BARRE)} ${String(HAUTEUR)}`} aria-hidden="true" focusable="false"
          preserveAspectRatio="none" className="courbe-graphique">
          {courbe.points.map((point, rang) => {
            const hauteur = hauteurRelative(point.cas, maximum);
            return <rect key={point.debut} x={rang * LARGEUR_BARRE + 2} y={HAUTEUR - hauteur} width={LARGEUR_BARRE - 4} height={hauteur} />;
          })}
        </svg>
        <figcaption>{t(`analytique.courbe.legende.${courbe.granularite}`)}</figcaption>
        <table>
          <caption>{t("analytique.courbe.tableau")}</caption>
          <thead>
            <tr>
              <th scope="col">{t(`analytique.courbe.pas.${courbe.granularite}`)}</th>
              <th scope="col">{t("analytique.courbe.cas")}</th>
            </tr>
          </thead>
          <tbody>
            {pages.visibles.map((point) => (
              <tr key={point.debut}>
                <td>{point.debut}</td>
                <td>{point.cas}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <PaginationSiLongue libelle={t("analytique.courbe.tableau")} liste={pages} />
      </figure>
      <TableauVentilation ventilation={courbe.ventilation} installations={installations} />
    </>
  );
}
