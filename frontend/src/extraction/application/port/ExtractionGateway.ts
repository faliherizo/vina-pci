import type { CleEmise, NouvelleCle, PageClesExtraction } from "../../domaine/modele/CleExtraction";

/** Clés d'extraction de la personne connectée (ST-45, ADR 0049, UI-90). */
export interface ExtractionGateway {
  lister(page: number): Promise<PageClesExtraction>;
  emettre(nouvelle: NouvelleCle): Promise<CleEmise>;
  revoquer(cle: string): Promise<void>;
}
