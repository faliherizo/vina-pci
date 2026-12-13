/** Clés de cache, toujours préfixées du tenant. */
export const clesTransmission = {
  referentiel: (locataire: string) => ["transmission", locataire, "referentiel"] as const,
  designation: (locataire: string) => ["transmission", locataire, "designation"] as const,
  file: (locataire: string, page: number, statut = "") => ["transmission", locataire, "file", page, statut] as const,
  files: (locataire: string) => ["transmission", locataire, "file"] as const,
};
