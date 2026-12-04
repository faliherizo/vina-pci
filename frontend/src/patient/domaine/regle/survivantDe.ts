import type { FusionDossiers } from "../modele/Patient";

/** Dossier qui a absorbé ce patient par une fusion active (ST-38, R-4) ; nul si le dossier est courant. */
export function survivantDe(patient: string, fusions: readonly FusionDossiers[]): string | null {
  return fusions.find((fusion) => fusion.active && fusion.absorbeId === patient)?.survivantId ?? null;
}
