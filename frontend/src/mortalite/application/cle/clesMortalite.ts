import type { CriteresRapportMortalite } from "../../domaine/modele/Mortalite";

/** Clés de cache, toujours préfixées du tenant. */
export const clesMortalite = {
  tout: (locataire: string) => ["mortalite", locataire] as const,
  deces: (locataire: string, patient: string) => ["mortalite", locataire, "deces", patient] as const,
  rapport: (locataire: string, criteres: CriteresRapportMortalite) => ["mortalite", locataire, "rapport", criteres] as const,
  installations: (locataire: string) => ["mortalite", locataire, "installations"] as const,
  agents: (locataire: string) => ["mortalite", locataire, "agents"] as const,
  programmes: (locataire: string) => ["mortalite", locataire, "programmes"] as const,
};
