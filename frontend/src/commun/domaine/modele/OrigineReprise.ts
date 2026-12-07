/** Notes complémentaires et prélèvement d'origine d'une donnée reprise du système maison (ST-54) ; champ inconnu à null. */
export interface OrigineReprise {
  readonly notes: string | null;
  readonly prelevementLe: string | null;
  readonly resultat: string | null;
}
