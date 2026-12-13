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

/** Au-delà, les motifs de trait s'épuisent et les courbes superposées ne se distinguent plus (WCAG 1.4.1). */
export const SERIES_SUPERPOSABLES = 6;

/** ST-72 (réponse E-133) : au-delà de six séries, une petite courbe par série plutôt que des courbes superposées. */
export function estEnPetitsMultiples(comparaison: ComparaisonCourbes): boolean {
  return comparaison.series.length > SERIES_SUPERPOSABLES;
}

/** Plus grand nombre de cas d'un pas, toutes séries confondues : l'échelle commune du graphique superposé. */
export function maximumComparaison(comparaison: ComparaisonCourbes): number {
  return Math.max(0, ...comparaison.series.flatMap((serie) => serie.points.map((point) => point.cas)));
}
