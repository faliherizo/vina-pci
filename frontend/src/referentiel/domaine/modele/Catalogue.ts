import type { Libelles } from "../../../commun/domaine/modele/Libelles";

/** Liste de valeurs administrée par le tenant (MT-04) : aucune n'est définie par le logiciel. */
export interface Catalogue {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
}

/** Valeur d'un catalogue, en vigueur de `effetDu` inclus à `effetAu` exclu ; jamais supprimée, seulement retirée. */
export interface ValeurCatalogue {
  readonly id: string;
  readonly catalogueId: string;
  readonly code: string;
  readonly libelles: Libelles;
  readonly ordre: number;
  readonly effetDu: string;
  readonly effetAu: string | null;
  readonly estEnVigueur: boolean;
}

/** Traduction d'un code émis par un système source vers une valeur du catalogue. */
export interface Correspondance {
  readonly id: string;
  readonly catalogueId: string;
  readonly systemeSource: string;
  readonly codeSource: string;
  readonly valeurId: string;
  readonly codeValeur: string;
  readonly effetDu: string;
  readonly effetAu: string | null;
  readonly estEnVigueur: boolean;
}

/** Une page d'une liste paginée côté serveur (normes §5). */
export interface PageDe<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
}

/** Libellés saisis : le français est obligatoire, l'anglais facultatif (vide = absent). */
export interface LibellesSaisis {
  readonly francais: string;
  readonly anglais: string;
}

export interface NouveauCatalogue {
  readonly code: string;
  readonly libelles: LibellesSaisis;
}

/** `ordre` et `effetDu` vides : le serveur range la valeur en tête et la met en vigueur aujourd'hui. */
export interface NouvelleValeur {
  readonly code: string;
  readonly libelles: LibellesSaisis;
  readonly ordre: string;
  readonly effetDu: string;
}

/** `effetDu` vide : la correspondance s'applique dès aujourd'hui. */
export interface NouvelleCorrespondance {
  readonly systemeSource: string;
  readonly codeSource: string;
  readonly valeurId: string;
  readonly effetDu: string;
}

/** Une valeur se retire une seule fois. */
export function peutEtreRetiree(valeur: ValeurCatalogue): boolean {
  return valeur.effetAu === null;
}
