import type { LigneVentilee, VentilationParPeriode } from "../modele/Analytique";

/** Une valeur de l'axe croisée avec les périodes : sa ligne sur l'exercice et, par période, sa ligne ou rien (H-2 : « — »). */
export interface RangeeCroisee {
  readonly valeur: LigneVentilee;
  readonly exercice: LigneVentilee | null;
  readonly periodes: readonly (LigneVentilee | null)[];
}

/**
 * Rangées du tableau croisé (ST-27) : les valeurs de l'exercice dans leur ordre, puis celles qui n'apparaîtraient que dans une
 * période ; chaque cellule est la ligne de la valeur dans la période, ou null.
 */
export function rangeesCroisees(croisement: VentilationParPeriode): readonly RangeeCroisee[] {
  const valeurs = new Map<string, LigneVentilee>();
  const lignes = [croisement.exercice.lignes, ...croisement.periodes.map((colonne) => colonne.ventilation.lignes)].flat();
  lignes.forEach((ligne) => { if (!valeurs.has(ligne.cle)) valeurs.set(ligne.cle, ligne); });
  const dans = (source: readonly LigneVentilee[], cle: string) => source.find((ligne) => ligne.cle === cle) ?? null;
  return [...valeurs.values()].map((valeur) => ({ valeur, exercice: dans(croisement.exercice.lignes, valeur.cle),
    periodes: croisement.periodes.map((colonne) => dans(colonne.ventilation.lignes, valeur.cle)) }));
}
