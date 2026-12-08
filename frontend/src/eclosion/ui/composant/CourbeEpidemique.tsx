import { useTranslation } from "react-i18next";
import type { PointCourbe } from "../../domaine/modele/Eclosion";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

interface Proprietes {
  readonly points: readonly PointCourbe[];
}

const HAUTEUR = 120;
const LARGEUR_BARRE = 24;

/**
 * Courbe épidémique de l'éclosion (EF-008, CA-4) : cas par date de début, jours sans cas compris. Le graphique est décoratif
 * pour les technologies d'assistance, qui lisent le tableau qui le double (WCAG 1.1.1) ; les barres ne portent aucune information
 * par la seule couleur.
 */
export function CourbeEpidemique({ points }: Proprietes) {
  const { t } = useTranslation();
  const pages = useListePaginee(points, SANS_FILTRE);
  if (points.length === 0) return <p>{t("eclosion.courbe.vide")}</p>;
  const maximum = Math.max(...points.map((point) => point.nombre));
  return (
    <figure className="courbe">
      <svg viewBox={`0 0 ${String(points.length * LARGEUR_BARRE)} ${String(HAUTEUR)}`} aria-hidden="true" focusable="false"
        preserveAspectRatio="none" className="courbe-graphique">
        {points.map((point, rang) => {
          const hauteur = (point.nombre / maximum) * (HAUTEUR - 4);
          return <rect key={point.jour} x={rang * LARGEUR_BARRE + 2} y={HAUTEUR - hauteur} width={LARGEUR_BARRE - 4} height={hauteur} />;
        })}
      </svg>
      <figcaption>{t("eclosion.courbe.legende")}</figcaption>
      <table>
        <caption>{t("eclosion.courbe.tableau")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("eclosion.courbe.jour")}</th>
            <th scope="col">{t("eclosion.courbe.nombre")}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((point) => (
            <tr key={point.jour}>
              <td>{point.jour}</td>
              <td>{point.nombre}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("eclosion.courbe.tableau")} liste={pages} />
    </figure>
  );
}
