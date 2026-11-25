import type { CriteresRapport } from "../../domaine/modele/Evenement";

/** Clés de cache, toujours préfixées du tenant. */
export const clesEvenement = {
  tout: (locataire: string) => ["evenement", locataire] as const,
  patient: (locataire: string, patient: string, page: number) => ["evenement", locataire, "patient", patient, page] as const,
  formulaires: (locataire: string) => ["evenement", locataire, "formulaires"] as const,
  installations: (locataire: string) => ["evenement", locataire, "installations"] as const,
  alertes: (locataire: string) => ["evenement", locataire, "alertes"] as const,
  rapport: (locataire: string, criteres: CriteresRapport) => ["evenement", locataire, "rapport", criteres] as const,
};
