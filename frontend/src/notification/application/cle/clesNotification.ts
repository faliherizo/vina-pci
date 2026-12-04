/** Clés de cache, toujours préfixées du tenant. */
export const clesNotification = {
  destinataires: (locataire: string) => ["notification", locataire, "destinataires"] as const,
  boite: (locataire: string, page: number) => ["notification", locataire, "boite", page] as const,
  parametres: (locataire: string) => ["notification", locataire, "parametres"] as const,
  /** Préfixe commun des avis de l'utilisateur (liste et compteur), invalidé après une lecture. */
  avis: (locataire: string) => ["notification", locataire, "avis"] as const,
  pageAvis: (locataire: string, page: number) => ["notification", locataire, "avis", "page", page] as const,
  nonLus: (locataire: string) => ["notification", locataire, "avis", "non-lus"] as const,
};
