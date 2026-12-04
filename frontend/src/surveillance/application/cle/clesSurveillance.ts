/** Clés de cache, toujours préfixées du tenant. */
export const clesSurveillance = {
  definitions: (locataire: string) => ["surveillance", locataire, "definitions"] as const,
  parametres: (locataire: string) => ["surveillance", locataire, "parametres"] as const,
  cas: (locataire: string) => ["surveillance", locataire, "cas"] as const,
  page: (locataire: string, page: number, patient: string | null, acquisition: string | null = null) =>
    ["surveillance", locataire, "cas", "page", page, patient, acquisition] as const,
  seuil: (locataire: string) => ["surveillance", locataire, "parametres", "acquisition"] as const,
  detail: (locataire: string, id: string) => ["surveillance", locataire, "cas", "detail", id] as const,
  /** Sous les définitions : relu avec elles après un import ou une rédaction. */
  jeuReference: (locataire: string) => ["surveillance", locataire, "definitions", "jeu-reference"] as const,
  installations: (locataire: string) => ["surveillance", locataire, "installations"] as const,
};
