import type { DemandeComparaisonCourbes, DemandeCourbe, DemandeResultat, DemandeVentilation } from "../../domaine/modele/Analytique";

/** Clés de cache, toujours préfixées du tenant. */
export const clesAnalytique = {
  tout: (locataire: string) => ["analytique", locataire] as const,
  indicateurs: (locataire: string) => ["analytique", locataire, "indicateurs"] as const,
  resultat: (locataire: string, demande: DemandeResultat) =>
    ["analytique", locataire, "resultat", demande.indicateurId, demande.installationId, demande.debut, demande.fin] as const,
  courbe: (locataire: string, demande: DemandeCourbe) =>
    ["analytique", locataire, "courbe", demande.programmeId, demande.installationId, demande.debut, demande.fin, demande.granularite] as const,
  comparaison: (locataire: string, demande: DemandeComparaisonCourbes | null) => ["analytique", locataire, "comparaison", demande?.programmeId,
    demande?.mode, demande?.installations.join(","), demande?.debut, demande?.fin, demande?.granularite] as const,
  ventilation: (locataire: string, demande: DemandeVentilation) => ["analytique", locataire, "ventilation", demande.indicateurId,
    demande.installationId, demande.debut, demande.fin, demande.axe, demande.exerciceId] as const,
  ventilationParPeriode: (locataire: string, demande: DemandeVentilation | null) => ["analytique", locataire, "ventilation-periodes",
    demande?.indicateurId, demande?.installationId, demande?.axe, demande?.exerciceId] as const,
  exercices: (locataire: string) => ["analytique", locataire, "exercices"] as const,
  tranchesAge: (locataire: string) => ["analytique", locataire, "tranches-age"] as const,
  parametres: (locataire: string) => ["analytique", locataire, "parametres"] as const,
  installations: (locataire: string) => ["analytique", locataire, "installations"] as const,
};
