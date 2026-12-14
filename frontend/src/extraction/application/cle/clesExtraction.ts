/** Clés de cache, toujours préfixées du tenant. */
export const clesExtraction = {
  tout: (locataire: string) => ["extraction", locataire] as const,
  page: (locataire: string, page: number) => ["extraction", locataire, "cles", page] as const,
  comptesOdbc: (locataire: string) => ["extraction", locataire, "comptes-odbc"] as const,
};
