/** Clés de cache, toujours préfixées du tenant : aucune donnée d'un tenant n'est servie à un autre. */
export const clesOrganisation = {
  installations: (locataire: string) => ["organisation", locataire, "installations"] as const,
  types: (locataire: string) => ["organisation", locataire, "types"] as const,
  unites: (locataire: string, installation: string) => ["organisation", locataire, "installations", installation, "unites"] as const,
};
