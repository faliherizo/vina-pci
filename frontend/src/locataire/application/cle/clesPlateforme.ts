import type { FiltresRegistre } from "../../domaine/modele/Locataire";

/** Clés de cache de la console : préfixées de la portée plateforme (aucun tenant). */
export const clesPlateforme = {
  tout: () => ["plateforme"] as const,
  registre: (page: number, filtres: FiltresRegistre) => ["plateforme", "locataires", page, filtres.recherche.trim(), filtres.statut] as const,
  synthese: () => ["plateforme", "synthese"] as const,
  locatairesDuModule: (code: string, page: number) => ["plateforme", "modules-locataires", code, page] as const,
  locataire: (id: string) => ["plateforme", "locataire", id] as const,
  destruction: (id: string) => ["plateforme", "destruction", id] as const,
  fournisseur: (id: string) => ["plateforme", "fournisseur-identite", id] as const,
  modules: (id: string) => ["plateforme", "modules", id] as const,
  modulesPlateforme: () => ["plateforme", "modules-plateforme"] as const,
  offres: () => ["plateforme", "offres"] as const,
  abonnement: (id: string) => ["plateforme", "abonnement", id] as const,
  taxes: () => ["plateforme", "taxes"] as const,
  prefactures: (periode: string) => ["plateforme", "prefactures", periode] as const,
  arrets: (page: number) => ["plateforme", "arrets", page] as const,
};
