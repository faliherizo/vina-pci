import type { CriteresRecherche } from "../../domaine/modele/Patient";

/** Clés de cache, toujours préfixées du tenant. La valeur démasquée n'est jamais mise en cache. */
export const clesPatient = {
  recherche: (locataire: string, criteres: CriteresRecherche) => ["patient", locataire, "recherche", criteres] as const,
  libellesTypes: (locataire: string) => ["patient", locataire, "libelles-types"] as const,
  fiche: (locataire: string, id: string) => ["patient", locataire, "fiche", id] as const,
  parametres: (locataire: string) => ["patient", locataire, "parametres"] as const,
};
