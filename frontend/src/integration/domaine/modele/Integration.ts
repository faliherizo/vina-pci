/** Connecteur d'un système source du tenant (ST-01) : sa configuration est une donnée du tenant, jamais du code. */
export interface Connecteur {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
  readonly systemeSource: string;
  readonly installationId: string;
  readonly typeDossier: string;
  readonly typeProvincial: string | null;
  /** ST-30 : installation lue dans chaque message (PV1-3.4), pour un flux consolidé. */
  readonly estInstallationParMessage: boolean;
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
  readonly estInstallationParMessage: boolean;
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

/** Rejets d'une cause dans un lot de migration : code stable, nombre, identifiants de contrôle (MSH-10) en échantillon. */
export interface CauseRejet {
  readonly code: string;
  readonly nombre: number;
  readonly echantillons: readonly string[];
}

/** Champ d'un mouvement d'admission lu dans un CSV (ST-29) ; le tenant nomme la colonne qui le porte. */
export type ChampCsv = "EVENEMENT" | "MOMENT" | "DOSSIER" | "VISITE" | "NAM" | "NOM" | "PRENOM" | "NAISSANCE" | "SEXE" | "UNITE"
  | "TYPE_ADMISSION" | "CONTROLE";

/** Événements ADT que la réception applique (ST-01, ST-16 a). */
export type EvenementHl7 = "A01" | "A02" | "A03" | "A08" | "A12" | "A13";

/**
 * Description d'un CSV d'admissions (ST-29) : séparateur, colonne de chaque champ, valeur du fichier pour chaque événement HL7,
 * formats du moment et de la naissance. Les colonnes et valeurs laissées vides ne sont pas transmises.
 */
export interface DescriptionCsv {
  readonly separateur: string;
  readonly colonnes: Readonly<Partial<Record<ChampCsv, string>>>;
  readonly evenements: Readonly<Partial<Record<EvenementHl7, string>>>;
  readonly formatMoment: string;
  readonly formatNaissance: string;
}

/** Rapport de réconciliation d'un lot de migration (ST-10) : aucun contenu de message, seulement des volumes et des causes. */
export interface LotMigration {
  readonly id: string;
  readonly connecteur: string;
  readonly chargeLe: string;
  readonly lus: number;
  readonly traites: number;
  readonly sansEffet: number;
  readonly doublons: number;
  readonly rejetes: number;
  readonly tauxRejet: number;
  readonly causes: readonly CauseRejet[];
}

export interface PageLots {
  readonly elements: readonly LotMigration[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/** Écouteur MLLP d'un connecteur (ST-15, règle 11) : déclaré par l'exploitant, consulté en lecture seule. */
export interface Ecouteur {
  readonly connecteur: string;
  readonly port: number;
  readonly estChiffre: boolean;
  readonly estMutuel: boolean;
  readonly estALEcoute: boolean;
  readonly connexionsActives: number;
  /** Dernier message reçu depuis le démarrage ; null s'il n'y en a pas eu. */
  readonly dernierMessage: string | null;
}

/** Nature des données reprises du système maison : portages (ST-47), précautions additionnelles (ST-48), cas de surveillance (ST-49), éclosions (ST-50). */
export type NatureReprise = "PORTAGE" | "PRECAUTION" | "CAS" | "ECLOSION";

/** Donnée d'un fichier de reprise du système maison, toutes natures confondues (ST-47 à ST-50 ; identité de l'usager, ST-53). */
export type ChampReprise = "IDENTIFIANT" | "AGENT" | "INSTALLATION" | "TYPE" | "MOTIF" | "DEBUT" | "FIN" | "MOTIF_FIN" | "MOTIF_LEVEE"
  | "PROGRAMME" | "ETAT" | "NUMERO" | "INSTALLATIONS" | "CATEGORIE" | "MESURES" | "CLOTURE" | "NOM" | "PRENOM" | "NAISSANCE" | "NOTES"
  | "PRELEVEMENT" | "RESULTAT";

/** Description d'un fichier de reprise qui ne suit pas le gabarit (ST-47, CA-3) : séparateur, colonne de chaque donnée, format des dates. */
export interface DescriptionReprise {
  readonly separateur: string;
  readonly colonnes: Readonly<Partial<Record<ChampReprise, string>>>;
  readonly formatDate: string;
}

/**
 * Reprise demandée par le pilote : contenu lu dans le navigateur, type d'identifiant (vide pour les éclosions, qui ne désignent aucun patient),
 * système source, hors gabarit, description, et portée (ST-52) : date « depuis » (nulle : deux ans) et codes d'agent retenus (aucun : tous).
 */
export interface DemandeReprise {
  readonly contenu: string;
  readonly typeIdentifiant: string;
  readonly systemeSource: string;
  readonly description: DescriptionReprise | null;
  readonly depuis: string | null;
  readonly agents: readonly string[];
}

/** Rapport d'une reprise (ST-47, CA-5) : portée appliquée (ST-52 ; date nulle avant ST-52) et volumes, aucune valeur du fichier. */
export interface Reprise {
  readonly id: string;
  readonly nature: string;
  readonly chargeLe: string;
  readonly depuis: string | null;
  readonly agents: readonly string[];
  readonly lues: number;
  readonly reprises: number;
  readonly horsProfondeur: number;
  readonly doublons: number;
  readonly rejetees: number;
  readonly tauxRejet: number;
}

export interface PageReprises {
  readonly elements: readonly Reprise[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

/** Ligne rejetée d'une reprise : numéro dans le fichier (en-tête = 1) et code stable du motif. */
export interface LigneRejetee {
  readonly ligne: number;
  readonly code: string;
}

export interface PageRejets {
  readonly elements: readonly LigneRejetee[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}
