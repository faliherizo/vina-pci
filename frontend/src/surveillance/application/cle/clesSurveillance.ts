/** Clés de cache, toujours préfixées du tenant. */
export const clesSurveillance = {
  definitions: (locataire: string) => ["surveillance", locataire, "definitions"] as const,
  parametres: (locataire: string) => ["surveillance", locataire, "parametres"] as const,
};
