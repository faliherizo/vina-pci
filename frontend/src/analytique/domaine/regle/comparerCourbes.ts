import type { Courbe, PointCompare } from "../modele/Analytique";

function casAu(courbe: Courbe, debut: string): number {
  return courbe.points.find((point) => point.debut === debut)?.cas ?? 0;
}

/** Aligne deux courbes de même période et de même pas, pas par pas (ordre chronologique) ; un pas absent d'une courbe compte 0 cas. */
export function comparerCourbes(courbe: Courbe, comparee: Courbe): readonly PointCompare[] {
  const debuts = [...new Set([...courbe.points, ...comparee.points].map((point) => point.debut))].sort();
  return debuts.map((debut) => ({ debut, cas: casAu(courbe, debut), casCompares: casAu(comparee, debut) }));
}
