import type { FiltresBillets } from "../../domaine/modele/Billet";

/** Clés de cache des billets du demandeur, préfixées du tenant de la session. */
export const clesSoutien = {
  tout: (locataire: string) => ["soutien", locataire] as const,
  mesBillets: (locataire: string, page: number) => ["soutien", locataire, "billets", page] as const,
  monBillet: (locataire: string, id: string) => ["soutien", locataire, "billet", id] as const,
};

/** Clés de cache de la file de l'éditeur : préfixées de la portée plateforme (aucun tenant). */
export const clesBilletsPlateforme = {
  tout: () => ["plateforme", "billets"] as const,
  file: (filtres: FiltresBillets, page: number) => ["plateforme", "billets", "file", filtres, page] as const,
  synthese: () => ["plateforme", "billets", "synthese"] as const,
  billet: (id: string) => ["plateforme", "billets", "billet", id] as const,
};
