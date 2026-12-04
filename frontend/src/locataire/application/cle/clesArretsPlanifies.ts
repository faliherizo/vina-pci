/** Clés de cache du bandeau d'arrêt, préfixées du tenant de la session. */
export const clesArretsPlanifies = {
  enVigueur: (locataire: string) => ["arrets-planifies", locataire] as const,
};
