/** Clés de cache, toujours préfixées du tenant. */
export const clesEclosion = {
  tout: (locataire: string) => ["eclosion", locataire] as const,
  registre: (locataire: string, page: number, ouvertes: boolean) => ["eclosion", locataire, "registre", page, ouvertes] as const,
  fiche: (locataire: string, id: string) => ["eclosion", locataire, "fiche", id] as const,
  signaux: (locataire: string) => ["eclosion", locataire, "signaux"] as const,
  parametres: (locataire: string) => ["eclosion", locataire, "parametres"] as const,
  installations: (locataire: string) => ["eclosion", locataire, "installations"] as const,
  cas: (locataire: string, page: number) => ["eclosion", locataire, "cas", page] as const,
};
