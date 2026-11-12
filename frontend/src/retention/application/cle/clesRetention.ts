/** Clés de cache, toujours préfixées du tenant. */
export const clesRetention = {
  durees: (locataire: string) => ["retention", locataire, "durees"] as const,
  purges: (locataire: string, page: number) => ["retention", locataire, "purges", page] as const,
};
