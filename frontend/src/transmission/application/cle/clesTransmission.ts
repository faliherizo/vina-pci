/** Clés de cache, toujours préfixées du tenant. */
export const clesTransmission = {
  referentiel: (locataire: string) => ["transmission", locataire, "referentiel"] as const,
  designation: (locataire: string) => ["transmission", locataire, "designation"] as const,
  file: (locataire: string, page: number) => ["transmission", locataire, "file", page] as const,
};
