/** Durée d'exposition décomposée en heures et minutes, pour un libellé traduit (ST-17). */
export function heuresMinutes(totalMinutes: number): { readonly heures: number; readonly minutes: number } {
  return { heures: Math.floor(totalMinutes / 60), minutes: totalMinutes % 60 };
}
