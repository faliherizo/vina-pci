/** Clés de cache, toujours préfixées du tenant. */
export const clesEvenement = {
  tout: (locataire: string) => ["evenement", locataire] as const,
  patient: (locataire: string, patient: string, page: number) => ["evenement", locataire, "patient", patient, page] as const,
  formulaires: (locataire: string) => ["evenement", locataire, "formulaires"] as const,
  installations: (locataire: string) => ["evenement", locataire, "installations"] as const,
};
