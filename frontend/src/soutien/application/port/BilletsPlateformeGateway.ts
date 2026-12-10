import type { Billet, FiltresBillets, PageBillets, Priorite, ReponseEditeur, StatutFinal, SyntheseBillets } from "../../domaine/modele/Billet";

/** File des billets de tous les tenants, en portée plateforme (ST-68, CA-4 à CA-6, ADR 0060). */
export interface BilletsPlateformeGateway {
  /** Triée par échéance par le serveur. */
  file(filtres: FiltresBillets, page: number): Promise<PageBillets>;
  synthese(): Promise<SyntheseBillets>;
  billet(id: string): Promise<Billet>;
  /** Adresse `data:` de la capture ; chaque lecture est consignée par le serveur. */
  capture(id: string): Promise<string>;
  repondreAuDemandeur(id: string, reponse: ReponseEditeur): Promise<void>;
  reclasser(id: string, priorite: Priorite): Promise<void>;
  changerStatut(id: string, statut: StatutFinal): Promise<void>;
}
