/** Session de l'utilisateur : jeton d'accès et tenant qu'il désigne (le serveur reste seul juge du tenant). */
export interface FournisseurJeton {
  jeton(): string;
  locataire(): string;
}
