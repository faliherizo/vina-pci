import type { CriteresSejours } from "../../domaine/modele/Parcours";

/** Clés de cache, toujours préfixées du tenant. */
export const clesParcours = {
  sejours: (locataire: string, patient: string) => ["parcours", locataire, "sejours", patient] as const,
  liste: (locataire: string, criteres: CriteresSejours) => ["parcours", locataire, "liste", criteres] as const,
  installations: (locataire: string) => ["parcours", locataire, "installations"] as const,
};
