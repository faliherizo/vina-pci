/** Clés de cache, toujours préfixées du tenant. */
export const clesConfiguration = {
  tout: (locataire: string) => ["configuration", locataire] as const,
  session: (locataire: string) => ["configuration", locataire, "session"] as const,
  tableau: (locataire: string) => ["configuration", locataire, "tableau"] as const,
  formulaires: (locataire: string) => ["configuration", locataire, "formulaires"] as const,
  catalogues: (locataire: string) => ["configuration", locataire, "catalogues"] as const,
};
