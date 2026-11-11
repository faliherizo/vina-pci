/** Clés de cache, toujours préfixées du tenant. */
export const clesParcours = {
  sejours: (locataire: string, patient: string) => ["parcours", locataire, "sejours", patient] as const,
};
