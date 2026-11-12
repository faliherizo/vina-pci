/** Connecteur d'un système source du tenant (ST-01) : sa configuration est une donnée du tenant, jamais du code. */
export interface Connecteur {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly systemeSource: string;
  readonly installationId: string;
  readonly typeDossier: string;
  readonly typeProvincial: string | null;
  readonly estActif: boolean;
}

/** Champs vides : non renseignés (le serveur explique ce qui manque). */
export interface NouveauConnecteur {
  readonly code: string;
  readonly nom: string;
  readonly systemeSource: string;
  readonly installationId: string;
  readonly typeDossier: string;
  readonly typeProvincial: string;
}

/** Message en exception (UI-23) : en-tête et motif codé, jamais le contenu. */
export interface MessageEnException {
  readonly id: string;
  readonly connecteurId: string;
  readonly controle: string;
  readonly evenement: string;
  readonly motif: string;
  readonly recuLe: string;
}

export interface PageExceptions {
  readonly elements: readonly MessageEnException[];
  readonly page: number;
  readonly totalPages: number;
  /** Nombre d'éléments de toutes les pages (indicateurs des maquettes). */
  readonly total: number;
}

/** Installation proposée comme émettrice d'un connecteur. */
export interface InstallationEmettrice {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}
