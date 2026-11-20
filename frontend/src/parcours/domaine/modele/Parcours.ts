export type NatureMouvement = "ADMISSION" | "TRANSFERT" | "SORTIE";

/** Mouvement d'un séjour ; `annuleLe` non nul : annulé (A12, A13), conservé dans l'historique. */
export interface Mouvement {
  readonly unite: string;
  readonly debut: string;
  readonly nature: NatureMouvement;
  readonly annuleLe: string | null;
}

/** Code du système source et libellés de la valeur du catalogue désigné ; libellés vides : non traduit (ST-16 a). */
export interface CodeClinique {
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
}

/** Contexte clinique d'un séjour (ST-16 a) ; chaque élément est nul s'il n'a pas été transmis. */
export interface Clinique {
  readonly medecin: { readonly code: string; readonly nom: string } | null;
  readonly specialite: CodeClinique | null;
  readonly raison: CodeClinique | null;
  readonly diagnostic: { readonly code: string; readonly libelle: string } | null;
}

export const CLINIQUE_VIDE: Clinique = { medecin: null, specialite: null, raison: null, diagnostic: null };

/** Séjour d'un patient, provenance comprise (installation, numéro de visite) ; état calculé par le serveur. */
export interface Sejour {
  readonly id: string;
  readonly installation: string;
  readonly numeroVisite: string;
  readonly admisLe: string;
  readonly sortiLe: string | null;
  readonly uniteCourante: string | null;
  readonly mouvements: readonly Mouvement[];
  readonly clinique: Clinique;
}

/** Séjour de la liste d'une installation (ST-16 a) : lien vers la fiche par patientId, aucun nom ni identifiant du patient. */
export interface SejourListe {
  readonly id: string;
  readonly patientId: string;
  readonly numeroVisite: string;
  readonly admisLe: string;
  readonly sortiLe: string | null;
  readonly dureeJours: number;
  readonly clinique: Clinique;
}

export interface PageSejours {
  readonly elements: readonly SejourListe[];
  readonly page: number;
  readonly totalPages: number;
  readonly total: number;
}

export type TriSejours = "-admission" | "admission" | "-duree" | "duree" | "specialite" | "medecin";

/** Critères saisis ; une chaîne vide n'est pas transmise. */
export interface CriteresSejours {
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
  readonly specialite: string;
  readonly medecin: string;
  readonly dureeMin: string;
  readonly dureeMax: string;
  readonly tri: TriSejours;
  readonly page: number;
}

export interface InstallationParcours {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}
