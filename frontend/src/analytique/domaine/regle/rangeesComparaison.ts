import type { ComparaisonCourbes, RangeeComparaison } from "../modele/Analytique";

/**
 * Aligne les séries d'une comparaison par rang (ST-35, R-1) : le pas k de chaque série est comparé au pas k des autres, quelles
 * que soient leurs dates ; une série plus courte laisse ses cellules vides.
 */
export function rangeesComparaison(comparaison: ComparaisonCourbes): readonly RangeeComparaison[] {
  const longueur = Math.max(0, ...comparaison.series.map((serie) => serie.points.length));
  return Array.from({ length: longueur }, (_, rang) => ({
    debuts: comparaison.series.map((serie) => serie.points[rang]?.debut ?? null),
    cas: comparaison.series.map((serie) => serie.points[rang]?.cas ?? null),
  }));
}

/** Plus grand nombre de cas d'un pas, toutes séries confondues : l'échelle commune du graphique superposé. */
export function maximumComparaison(comparaison: ComparaisonCourbes): number {
  return Math.max(0, ...comparaison.series.flatMap((serie) => serie.points.map((point) => point.cas)));
}
