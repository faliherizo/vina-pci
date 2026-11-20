/** Clés de cache, toujours préfixées du tenant ; seuls les profils de connexion, lus avant toute session, n'en ont pas. */
export const clesIdentite = {
  profilsConnexion: () => ["identite", "connexion", "profils"] as const,
  fournisseurIdentite: () => ["identite", "connexion", "fournisseur"] as const,
  retourOrganisation: (code: string) => ["identite", "connexion", "retour", code] as const,
  tout: (locataire: string) => ["identite", locataire] as const,
  permissions: (locataire: string) => ["identite", locataire, "permissions"] as const,
  roles: (locataire: string) => ["identite", locataire, "roles"] as const,
  utilisateurs: (locataire: string) => ["identite", locataire, "utilisateurs"] as const,
  attributions: (locataire: string, utilisateur: string) => ["identite", locataire, "utilisateurs", utilisateur, "attributions"] as const,
  installations: (locataire: string) => ["identite", locataire, "installations"] as const,
};
