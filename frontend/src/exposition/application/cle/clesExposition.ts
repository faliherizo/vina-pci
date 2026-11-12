/** Clés de cache, toujours préfixées du tenant. */
export const clesExposition = {
  tout: (locataire: string) => ["exposition", locataire] as const,
  patient: (locataire: string, patient: string, page: number) => ["exposition", locataire, "patient", patient, page] as const,
  denominateurs: (locataire: string, installation: string, debut: string, fin: string) =>
    ["exposition", locataire, "denominateurs", installation, debut, fin] as const,
  parametres: (locataire: string) => ["exposition", locataire, "parametres"] as const,
  installations: (locataire: string) => ["exposition", locataire, "installations"] as const,
};
