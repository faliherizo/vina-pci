/** Priorités de l'annexe 5 du devis (niveaux de services), de la plus urgente à la simple information (ST-68). */
export const PRIORITES = ["P1", "P2", "P3", "P4"] as const;
export type Priorite = (typeof PRIORITES)[number];

/** Cycle de vie d'un billet ; seul le serveur décide d'une transition (409 `soutien.transition-invalide`). */
export const STATUTS_BILLET = ["NOUVEAU", "PRIS_EN_CHARGE", "EN_ATTENTE_DEMANDEUR", "RESOLU", "FERME"] as const;
export type StatutBillet = (typeof STATUTS_BILLET)[number];

/** Statuts que l'opérateur choisit lui-même ; les autres découlent des réponses. */
export type StatutFinal = "RESOLU" | "FERME";

export type AuteurMessage = "DEMANDEUR" | "EDITEUR";

/** Formats de capture acceptés par le serveur, reconnus par leur signature binaire. */
export type TypeCapture = "image/png" | "image/jpeg";

/** Billet dans une liste ; `echeance` est celle de l'étape en cours, `locataireCode` vaut `null` en portée du tenant. */
export interface ResumeBillet {
  readonly id: string;
  readonly titre: string;
  readonly priorite: Priorite;
  readonly statut: StatutBillet;
  readonly creeLe: string;
  readonly echeance: string;
  readonly estEnRetard: boolean;
  readonly locataireCode: string | null;
}

export interface MessageBillet {
  readonly auteur: AuteurMessage;
  readonly texte: string;
  readonly envoyeLe: string;
}

/** Lecture de la capture par l'éditeur, consignée et montrée au demandeur (ADR 0060, transparence). */
export interface ConsultationCapture {
  readonly consulteeLe: string;
}

export interface Billet extends ResumeBillet {
  readonly description: string;
  readonly ecran: string;
  readonly demandeur: string;
  readonly echeancePriseEnCharge: string;
  readonly echeanceResolution: string;
  readonly prisEnChargeLe: string | null;
  readonly resoluLe: string | null;
  readonly aCapture: boolean;
  readonly messages: readonly MessageBillet[];
  readonly consultationsCapture: readonly ConsultationCapture[];
}

export interface PageBillets {
  readonly elements: readonly ResumeBillet[];
  readonly page: number;
  readonly taille: number;
  readonly total: number;
  readonly totalPages: number;
}

/** Image de l'écran, en base64 sans préfixe `data:`. */
export interface Capture {
  readonly base64: string;
  readonly type: TypeCapture;
}

/** Signalement saisi par l'utilisateur ; `capture` vaut `null` s'il l'a retirée ou si elle n'a pas pu être prise. */
export interface NouveauBillet {
  readonly titre: string;
  readonly description: string;
  readonly priorite: Priorite | null;
  readonly ecran: string;
  readonly capture: Capture | null;
  readonly consentementEnvoi: boolean;
  readonly attestationCapture: boolean;
}

/** Filtres de la file de l'éditeur ; `null` : tous. */
export interface FiltresBillets {
  readonly priorite: Priorite | null;
  readonly statut: StatutBillet | null;
  readonly ouverts: boolean;
}

export interface SyntheseBillets {
  readonly ouvertsParPriorite: Readonly<Record<Priorite, number>>;
  readonly enRetard: number;
}

export interface ReponseEditeur {
  readonly texte: string;
  readonly attendreDemandeur: boolean;
}
