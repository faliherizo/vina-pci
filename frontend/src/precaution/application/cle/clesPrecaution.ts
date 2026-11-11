/** Clés de cache, toujours préfixées du tenant. */
export const clesPrecaution = {
  precautions: (locataire: string, patient: string) => ["precaution", locataire, "precautions", patient] as const,
  page: (locataire: string, patient: string, page: number) => ["precaution", locataire, "precautions", patient, page] as const,
  parametres: (locataire: string) => ["precaution", locataire, "parametres"] as const,
  installations: (locataire: string) => ["precaution", locataire, "installations"] as const,
};
