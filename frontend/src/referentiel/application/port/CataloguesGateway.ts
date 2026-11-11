import type {
  Catalogue, Correspondance, NouveauCatalogue, NouvelleCorrespondance, NouvelleValeur, PageDe, ValeurCatalogue,
} from "../../domaine/modele/Catalogue";

/** Catalogues du tenant (référentiel borné), leurs valeurs et leurs correspondances (paginées côté serveur). */
export interface CataloguesGateway {
  listerCatalogues(): Promise<readonly Catalogue[]>;
  creerCatalogue(nouveau: NouveauCatalogue): Promise<string>;
  listerValeurs(catalogue: string, page: number): Promise<PageDe<ValeurCatalogue>>;
  /** Valeurs en vigueur aujourd'hui (première page, 100 au plus) : cibles possibles d'une correspondance. */
  listerValeursEnVigueur(catalogue: string): Promise<readonly ValeurCatalogue[]>;
  creerValeur(catalogue: string, nouvelle: NouvelleValeur): Promise<string>;
  retirerValeur(catalogue: string, valeur: string, date: string): Promise<void>;
  listerCorrespondances(catalogue: string, page: number): Promise<PageDe<Correspondance>>;
  creerCorrespondance(catalogue: string, nouvelle: NouvelleCorrespondance): Promise<string>;
}
