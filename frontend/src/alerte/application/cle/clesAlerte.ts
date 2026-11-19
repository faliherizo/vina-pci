import type { RechercheContacts } from "../../domaine/modele/Alerte";

/** Clés de cache, toujours préfixées du tenant. */
export const clesAlerte = {
  alertes: (locataire: string) => ["alerte", locataire, "alertes"] as const,
  file: (locataire: string, page: number, enAttente: boolean) => ["alerte", locataire, "alertes", page, enAttente] as const,
  portages: (locataire: string, patient: string) => ["alerte", locataire, "portages", patient] as const,
  page: (locataire: string, patient: string, page: number) => ["alerte", locataire, "portages", patient, page] as const,
  parametres: (locataire: string) => ["alerte", locataire, "parametres"] as const,
  installations: (locataire: string) => ["alerte", locataire, "installations"] as const,
  contacts: (locataire: string) => ["alerte", locataire, "contacts"] as const,
  recherche: (locataire: string, patient: string, recherche: RechercheContacts) =>
    ["alerte", locataire, "contacts", patient, recherche.debut, recherche.fin, recherche.minutesMinimales] as const,
};
