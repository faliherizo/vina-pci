import { useMemo } from "react";
import { useTranslation } from "react-i18next";
import type { ComparaisonCourbes, InstallationAnalytique, SerieCourbe } from "../../domaine/modele/Analytique";
import { hauteurRelative, libelleInstallation } from "../../domaine/regle/libelleAnalytique";
import { estEnPetitsMultiples, maximumComparaison, rangeesComparaison } from "../../domaine/regle/rangeesComparaison";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

interface Proprietes {
  readonly comparaison: ComparaisonCourbes;
  readonly installations: readonly InstallationAnalytique[];
}

const HAUTEUR = 100;
const PAS_HORIZONTAL = 24;

/** Coordonnées d'une ligne brisée : un sommet par pas, à l'échelle commune de toutes les séries. */
function sommets(serie: SerieCourbe, maximum: number): string {
  return serie.points.map((point, rang) => `${String(rang * PAS_HORIZONTAL)},${String(HAUTEUR - hauteurRelative(point.cas, maximum))}`)
    .join(" ");
}

/** Tracé d'exemple de la légende : même classe, donc même couleur et même motif de trait que la courbe. */
function Echantillon({ rang }: { readonly rang: number }) {
  return (
    <svg viewBox="0 0 32 8" width="32" height="8" aria-hidden="true" focusable="false" className="echantillon-serie">
      <line x1="0" y1="4" x2="32" y2="4" className={`serie-${String(rang)}`} />
    </svg>
  );
}

interface ProprietesTableau extends Proprietes {
  readonly libelles: readonly string[];
}

/** Tableau natif qui double le graphique (WCAG 1.1.1) : une rangée par rang, une colonne de cas par série. */
function TableauSeries({ comparaison, libelles }: ProprietesTableau) {
  const { t } = useTranslation();
  const rangees = useMemo(() => rangeesComparaison(comparaison), [comparaison]);
  const pages = useListePaginee(rangees, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("analytique.courbe.comparaison.series")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("analytique.courbe.comparaison.rang")}</th>
            {libelles.map((libelle) => <th key={libelle} scope="col">{libelle}</th>)}
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((rangee, rang) => (
            <tr key={rang}>
              <th scope="row">{rangee.debuts[0] ?? ""}</th>
              {rangee.cas.map((cas, colonne) => <td key={libelles[colonne]}>{cas ?? ""}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("analytique.courbe.comparaison.series")} liste={pages} />
    </>
  );
}

interface ProprietesMultiples {
  readonly comparaison: ComparaisonCourbes;
  readonly libelles: readonly string[];
  readonly maximum: number;
  readonly largeur: number;
}

/** Petits multiples (ST-72) : une petite courbe par série, à l'échelle commune, nommée en texte ; décoratifs, doublés du tableau. */
function PetitsMultiples({ comparaison, libelles, maximum, largeur }: ProprietesMultiples) {
  const { t } = useTranslation();
  return (
    <figcaption>
      <span>{t("analytique.courbe.comparaison.petitsMultiples")}</span>
      <ul className="petits-multiples">
        {comparaison.series.map((serie, rang) => (
          <li key={libelles[rang]}>
            <span className="titre-multiple">{libelles[rang]}</span>
            <svg viewBox={`0 0 ${String(largeur)} ${String(HAUTEUR)}`} aria-hidden="true" focusable="false" preserveAspectRatio="none"
              className="courbe-graphique courbes-comparees">
              <polyline points={sommets(serie, maximum)} className="serie-0" />
            </svg>
          </li>
        ))}
      </ul>
    </figcaption>
  );
}

/**
 * Courbes comparées (ST-35) : lignes superposées à l'échelle commune, chacune avec son motif de trait et sa légende textuelle (jamais
 * la seule couleur, WCAG 1.4.1), doublées d'un tableau aligné par rang. Le graphique est décoratif pour les technologies d'assistance.
 */
export function CourbesComparees({ comparaison, installations }: Proprietes) {
  const { t } = useTranslation();
  const maximum = maximumComparaison(comparaison);
  const largeur = Math.max(1, ...comparaison.series.map((serie) => serie.points.length - 1)) * PAS_HORIZONTAL;
  const libelles = comparaison.series.map((serie) => (comparaison.mode === "INSTALLATIONS" && serie.installationId !== null
    ? libelleInstallation(installations, serie.installationId)
    : t("analytique.courbe.comparaison.periode", { debut: serie.debut, fin: serie.fin })));
  if (estEnPetitsMultiples(comparaison)) {
    return (
      <figure className="courbe">
        <PetitsMultiples comparaison={comparaison} libelles={libelles} maximum={maximum} largeur={largeur} />
        <TableauSeries comparaison={comparaison} installations={installations} libelles={libelles} />
      </figure>
    );
  }
  return (
    <figure className="courbe">
      <svg viewBox={`0 0 ${String(largeur)} ${String(HAUTEUR)}`} aria-hidden="true" focusable="false" preserveAspectRatio="none"
        className="courbe-graphique courbes-comparees">
        {comparaison.series.map((serie, rang) => (
          <polyline key={libelles[rang]} points={sommets(serie, maximum)} className={`serie-${String(rang)}`} />
        ))}
      </svg>
      <figcaption>
        <span>{t("analytique.courbe.comparaison.legende")}</span>
        <ul className="legende-series">
          {libelles.map((libelle, rang) => <li key={libelle}><Echantillon rang={rang} /> {libelle}</li>)}
        </ul>
      </figcaption>
      <TableauSeries comparaison={comparaison} installations={installations} libelles={libelles} />
    </figure>
  );
}
