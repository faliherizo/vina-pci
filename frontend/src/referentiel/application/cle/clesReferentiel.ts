/** Clés de cache, toujours préfixées du tenant : aucune donnée d'un tenant n'est servie à un autre. */
export const clesReferentiel = {
  typesIdentifiant: (locataire: string) => ["referentiel", locataire, "types-identifiant"] as const,
};
