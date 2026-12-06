export type TypeCritere = "ORGANISME" | "SPECIMEN" | "DELAI_ADMISSION" | "EXPOSITION";

/** Critère d'une version : type du code, valeurs de catalogue du tenant ou seuil en heures. */
export interface Critere {
  readonly type: TypeCritere;
  readonly valeurs: readonly string[];
  readonly heures: number | null;
  /** Critère d'exposition (ST-03 bis) : délai maximal depuis le retrait, en heures. */
  readonly heuresRetrait?: number;
}

/** Version d'une définition ; `effetDu` nul : brouillon. */
export interface Version {
  readonly numero: number;
  readonly criteres: readonly Critere[];
  readonly auteur: string;
  readonly effetDu: string | null;
  readonly approbateur: string | null;
}

export interface Definition {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly programmeId: string;
  readonly versions: readonly Version[];
}

export interface ValeurCatalogue {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly estEnVigueur: boolean;
}

export interface CatalogueDisponible {
  readonly id: string;
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

export interface Transition {
  readonly departId: string;
  readonly arriveeId: string;
}

/** Workflow des cas (ST-02) : catalogues désignés et règles ; `etatInitialId` nul : non configuré. */
export interface WorkflowCas {
  readonly catalogueEtatsId: string | null;
  readonly catalogueMotifsId: string | null;
  readonly etatInitialId: string | null;
  readonly transitions: readonly Transition[];
}

/** Catalogue des programmes désigné (`null` : aucun), workflow des cas, valeurs proposées aux définitions, critères et décisions. */
export interface ParametresSurveillance {
  readonly catalogueProgrammesId: string | null;
  readonly workflow: WorkflowCas;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly programmes: readonly ValeurCatalogue[];
  readonly organismes: readonly ValeurCatalogue[];
  readonly specimens: readonly ValeurCatalogue[];
  readonly etats: readonly ValeurCatalogue[];
  readonly motifs: readonly ValeurCatalogue[];
  /** Types d'exposition désignés dans le module exposition (ST-03 bis) ; absents : aucun. */
  readonly expositions?: readonly ValeurCatalogue[];
}

export interface NouvelleDefinition {
  readonly code: string;
  readonly libelle: string;
  readonly programmeId: string;
}

export interface Simulation {
  readonly resultatsEvalues: number;
  readonly candidats: number;
  readonly estTronquee: boolean;
}

/** Origine d'un cas : détecté, déclaré, ou repris d'un système source par le pilote (ST-49, ADR 0053 ; jamais corrigeable). */
export type OrigineCas = { readonly nature: "detection"; readonly numeroVersion: number }
  | { readonly nature: "declaration"; readonly auteur: string }
  | { readonly nature: "reprise"; readonly systeme: string; readonly pilote: string };

/** Cas de surveillance (ST-02) ; `etatId` nul : état initial du workflow ; `version` à rappeler à toute écriture. */
export interface Cas {
  readonly id: string;
  readonly patientId: string;
  readonly programmeId: string;
  readonly installationId: string | null;
  readonly debut: string;
  readonly signaleLe: string;
  readonly origine: OrigineCas;
  readonly etatId: string | null;
  readonly version: number;
  /** Lieu d'acquisition qualifié à la création du cas d'après le seuil du tenant (ST-17). */
  readonly acquisition: AcquisitionCas;
}

/** Valeurs calculées par l'API (ADR 0025), et non une liste du tenant. */
export const ACQUISITIONS = ["NOSOCOMIALE", "COMMUNAUTAIRE", "INDETERMINEE"] as const;
export type AcquisitionCas = (typeof ACQUISITIONS)[number];

export interface PageCas {
  readonly elements: readonly Cas[];
  readonly page: number;
  readonly totalPages: number;
  /** Nombre d'éléments de toutes les pages (indicateurs des maquettes). */
  readonly total: number;
}

export interface DecisionCas {
  readonly id: string;
  readonly departId: string;
  readonly arriveeId: string;
  readonly motifId: string;
  readonly auteur: string;
  readonly decideLe: string;
  readonly numeroVersion: number | null;
}

export interface DetailCas {
  readonly cas: Cas;
  readonly decisions: readonly DecisionCas[];
}

/** Saisie d'un cas déclaré ou corrigé ; une valeur vide est refusée par l'API sur son champ. */
export interface SaisieCas {
  readonly programmeId: string;
  readonly installationId: string;
  readonly debut: string;
}

export interface ChoixDecision {
  readonly etatId: string;
  readonly motifId: string;
}

export interface InstallationCas {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

/** État d'une définition du jeu de référence au regard du tenant (ST-31). */
export type EtatReference = "NOUVELLE" | "MODIFIEE" | "A_JOUR" | "A_COMPLETER" | "BROUILLON_EN_COURS";

export interface DefinitionReference {
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly etat: EtatReference;
  /** Codes introuvables dans les catalogues du tenant (ex. « ORGANISME:ERV »). */
  readonly manquants: readonly string[];
}

/** Jeu de définitions de référence maintenu par l'éditeur (INSPQ), comparé aux définitions du tenant. */
export interface JeuReference {
  readonly revision: string;
  readonly definitions: readonly DefinitionReference[];
}

/** Définitions que l'import transformera en brouillons : nouvelles ou modifiées. */
export function nombreImportables(jeu: JeuReference): number {
  return jeu.definitions.filter((definition) => definition.etat === "NOUVELLE" || definition.etat === "MODIFIEE").length;
}
