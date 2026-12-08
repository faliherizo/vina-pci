import { useTranslation } from "react-i18next";
import type { Granularite, PointCompare } from "../../domaine/modele/Analytique";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

interface Proprietes {
  readonly points: readonly PointCompare[];
  readonly granularite: Granularite;
  readonly programme: string;
  readonly programmeCompare: string;
}

/** Deux courbes comparées pas par pas (A.7.4, EF-008) : tableau natif, une colonne par programme. */
export function TableauComparaison({ points, granularite, programme, programmeCompare }: Proprietes) {
  const { t } = useTranslation();
  const pages = useListePaginee(points, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("analytique.courbe.comparaison.titre")}</caption>
        <thead>
          <tr>
            <th scope="col">{t(`analytique.courbe.pas.${granularite}`)}</th>
            <th scope="col">{programme}</th>
            <th scope="col">{programmeCompare}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((point) => (
            <tr key={point.debut}>
              <th scope="row">{point.debut}</th>
              <td>{point.cas}</td>
              <td>{point.casCompares}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("analytique.courbe.comparaison.titre")} liste={pages} />
    </>
  );
}
