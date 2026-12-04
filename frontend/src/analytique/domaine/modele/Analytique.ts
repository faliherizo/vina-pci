import type { Libelles } from "../../../commun/domaine/modele/Libelles";

/** Dénominateurs proposés par le code (stratégies) ; le type d'exposition est une valeur du tenant. */
export type NomDenominateur = "PATIENTS_JOURS" | "EXPOSITION";
export type Granularite = "JOUR" | "SEMAINE";
export type FormatExport = "CSV" | "XLSX" | "DOCX" | "PPTX" | "PDF";

/** Formule d'un indicateur (ST-08, règle 1) : cas du programme aux états retenus (aucun : tous) ÷ dénominateur × multiplicateur. */
export interface Formule {
  readonly programmeId: string;
  readonly etats: readonly string[];
  readonly denominateur: NomDenominateur;
  readonly typeExpositionId: string | null;
  readonly multiplicateur: number;
}

export interface Indicateur {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
  readonly formule: Formule;
  readonly version: number;
}

/** Saisie brute d'une formule : champs vides possibles, refusés par champ par l'API. */
export interface SaisieFormule {
  readonly programmeId: string;
  readonly etats: readonly string[];
  readonly denominateur: string;
  readonly typeExpositionId: string;
  readonly multiplicateur: string;
}

export interface NouvelIndicateur {
  readonly code: string;
  readonly libelleFr: string;
  readonly libelleEn: string;
  readonly formule: SaisieFormule;
}

export interface DemandeResultat {
  readonly indicateurId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
}

/** Résultat d'un indicateur (CA-1) : valeur nulle si le dénominateur est nul (non calculable) ; installation nulle : toute la portée (ST-36). */
export interface ResultatIndicateur {
  readonly indicateur: Indicateur;
  readonly installationId: string | null;
  readonly debut: string;
  readonly fin: string;
  readonly numerateur: number;
  readonly denominateur: number;
  readonly valeur: number | null;
}

export interface DemandeCourbe {
  readonly programmeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
  readonly granularite: string;
}

export interface PointCourbe {
  readonly debut: string;
  readonly cas: number;
}

/** Un pas de la période et les cas de chacune des deux courbes comparées (A.7.4). */
export interface PointCompare {
  readonly debut: string;
  readonly cas: number;
  readonly casCompares: number;
}

export interface VentilationCourbe {
  readonly installationId: string;
  readonly cas: number;
}

/** Courbe épidémique (CA-4) : pas sans cas compris, ventilation par installation de la portée. */
export interface Courbe {
  readonly programmeId: string;
  readonly granularite: Granularite;
  readonly points: readonly PointCourbe[];
  readonly ventilation: readonly VentilationCourbe[];
}

/** Comparaison de la courbe (A.7.4, ST-35) : aucune, un second programme, l'année précédente ou plusieurs installations. */
export type ModeComparaisonCourbe = "AUCUNE" | "PROGRAMME" | "ANNEE_PRECEDENTE" | "INSTALLATIONS";

/** Modes calculés par le serveur (ST-35) : séries de même nombre de pas, comparées par rang. */
export type ModeComparaisonServeur = Extract<ModeComparaisonCourbe, "ANNEE_PRECEDENTE" | "INSTALLATIONS">;

/** Comparaison demandée au serveur (ST-35) : installations choisies (aucune : toute la portée, année précédente seulement). */
export interface DemandeComparaisonCourbes {
  readonly programmeId: string;
  readonly mode: ModeComparaisonServeur;
  readonly installations: readonly string[];
  readonly debut: string;
  readonly fin: string;
  readonly granularite: string;
}

/** Une courbe comparée : installation (nulle : toute la portée), bornes de sa période et ses pas. */
export interface SerieCourbe {
  readonly installationId: string | null;
  readonly debut: string;
  readonly fin: string;
  readonly points: readonly PointCourbe[];
}

/** Courbes comparées (ST-35), dans l'ordre d'affichage. */
export interface ComparaisonCourbes {
  readonly programmeId: string;
  readonly mode: ModeComparaisonServeur;
  readonly granularite: Granularite;
  readonly series: readonly SerieCourbe[];
}

/** Un rang de la comparaison : premier jour du pas dans chaque série et cas de chaque série (nul : série plus courte). */
export interface RangeeComparaison {
  readonly debuts: readonly (string | null)[];
  readonly cas: readonly (number | null)[];
}

/** Extraction de la liste des cas (CA-2, CA-3) : dé-identifiée sauf permission et motif. */
export interface DemandeExportCas {
  readonly programmeId: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
  readonly format: string;
  readonly nominatif: boolean;
  readonly motif: string;
}

export interface ValeurAnalytique {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
  readonly estEnVigueur: boolean;
}

export interface ParametresAnalytique {
  readonly programmes: readonly ValeurAnalytique[];
  readonly etats: readonly ValeurAnalytique[];
  readonly typesExposition: readonly ValeurAnalytique[];
}

export interface InstallationAnalytique {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

/** Axe de ventilation d'un taux (ST-16 b, règle 9). */
export type AxeVentilation = "SPECIALITE" | "MEDECIN" | "PERIODE_FINANCIERE" | "CHIRURGIEN" | "TYPE_CHIRURGIE"
  /** ST-24 : organismes du résultat déclencheur, sur le dénominateur du taux global. */
  | "PATHOGENE"
  /** ST-36 : mission de l'installation (type d'installation du tenant), sur l'installation choisie ou toute la portée. */
  | "MISSION"
  /** ST-36 b : unité occupée au jour du cas, clientèle de cette unité, tranche d'âge à l'admission (bornes du tenant). */
  | "UNITE" | "CLIENTELE" | "TRANCHE_AGE";

/** Tranche d'âge d'une ligne ventilée : première et dernière année incluses ; `fin` nulle pour la dernière tranche (ouverte). */
export interface TrancheAge {
  readonly debut: number;
  readonly fin: number | null;
}

/** Taux ventilé demandé : installation, période (axes du séjour) ou exercice (axe période financière). */
export interface DemandeVentilation extends DemandeResultat {
  readonly axe: AxeVentilation;
  readonly exerciceId: string;
}

/** Période numérotée d'un exercice financier, bornes incluses (dates ISO). */
export interface PeriodeFinanciere {
  readonly numero: number;
  readonly debut: string;
  readonly fin: string;
}

/** Une ligne d'un taux ventilé : valeur de l'axe (code, nom reçu, libellés traduits ou période) et son calcul. */
export interface LigneVentilee {
  readonly cle: string;
  readonly code: string;
  readonly nom: string | null;
  readonly libelles: Readonly<Record<string, string>>;
  readonly periode: PeriodeFinanciere | null;
  readonly numerateur: number;
  readonly denominateur: number;
  readonly valeur: number | null;
}

/** Taux ventilé (ST-16 b) : taux global, lignes par valeur et cas non attribués (sans taux). */
export interface ResultatVentile {
  readonly global: ResultatIndicateur;
  readonly axe: AxeVentilation;
  readonly lignes: readonly LigneVentilee[];
  readonly nonAttribues: number;
}

/** Une période de l'exercice et la ventilation de l'axe recalculée sur ses bornes (ST-27). */
export interface ColonnePeriode {
  readonly periode: PeriodeFinanciere;
  readonly ventilation: ResultatVentile;
}

/** Taux ventilé croisé avec les périodes financières (ST-27) : ventilation sur l'exercice, puis une colonne par période. */
export interface VentilationParPeriode {
  readonly exercice: ResultatVentile;
  readonly periodes: readonly ColonnePeriode[];
}

/** Exercice financier du tenant (ST-16 b, règle 11). */
export interface Exercice {
  readonly id: string;
  readonly nom: string;
  readonly periodes: readonly PeriodeFinanciere[];
}

/** Exercice saisi : nom et périodes dans l'ordre (dates ISO, vides : refusées par champ par l'API). */
export interface SaisieExercice {
  readonly nom: string;
  readonly periodes: readonly { readonly debut: string; readonly fin: string }[];
}

/** Méthodes de découpage proposées par le serveur (ST-16 b, H-6). */
export type StrategiePeriodes = "TREIZE_PERIODES" | "MENSUELLE";
