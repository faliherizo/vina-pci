import type { DemandeCourbe, DemandeResultat } from "../../domaine/modele/Analytique";

/** Clés de cache, toujours préfixées du tenant. */
export const clesAnalytique = {
  tout: (locataire: string) => ["analytique", locataire] as const,
  indicateurs: (locataire: string) => ["analytique", locataire, "indicateurs"] as const,
  resultat: (locataire: string, demande: DemandeResultat) =>
    ["analytique", locataire, "resultat", demande.indicateurId, demande.installationId, demande.debut, demande.fin] as const,
  courbe: (locataire: string, demande: DemandeCourbe) =>
    ["analytique", locataire, "courbe", demande.programmeId, demande.installationId, demande.debut, demande.fin, demande.granularite] as const,
  parametres: (locataire: string) => ["analytique", locataire, "parametres"] as const,
  installations: (locataire: string) => ["analytique", locataire, "installations"] as const,
};
