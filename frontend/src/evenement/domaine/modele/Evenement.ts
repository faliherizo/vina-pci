import type { Libelles } from "../../../commun/domaine/modele/Libelles";

export type TypeChamp = "TEXTE" | "NOMBRE" | "DATE" | "BOOLEEN" | "LISTE";

/** Valeur proposée à un champ de liste (ou libellé d'une valeur saisie). */
export interface OptionChamp {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
}

/** Champ d'une version publiée de formulaire (MT-06 b). */
export interface ChampSaisie {
  readonly code: string;
  readonly libelles: Libelles;
  readonly type: TypeChamp;
  readonly estObligatoire: boolean;
  readonly longueurMaximale: number | null;
  readonly minimum: number | null;
  readonly maximum: number | null;
  readonly options: readonly OptionChamp[];
}

export interface FormulaireSaisie {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
  readonly version: number;
  readonly champs: readonly ChampSaisie[];
}

/** Événement de la fiche, avec la version du formulaire de sa saisie et le libellé de ses valeurs de liste. */
export interface Evenement {
  readonly id: string;
  readonly formulaire: FormulaireSaisie | null;
  readonly version: number;
  readonly installationId: string;
  readonly moment: string;
  readonly valeurs: Readonly<Record<string, string>>;
  readonly valeursDeListe: Readonly<Record<string, OptionChamp>>;
  readonly declarePar: string;
}

/** Formulaire publié et sa désignation pour l'alerte de complication (ST-23). */
export interface FormulaireAlerte {
  readonly id: string;
  readonly code: string;
  readonly libelles: Libelles;
  readonly designe: boolean;
}

export interface NouvelEvenement {
  readonly formulaireId: string;
  readonly installationId: string;
  readonly moment: string;
  readonly valeurs: Readonly<Record<string, string>>;
}

export interface InstallationEvenement {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}

export interface Page<T> {
  readonly elements: readonly T[];
  readonly page: number;
  readonly totalPages: number;
}

/** Rapport demandé (ST-19, A.4.12) : formulaire, champ de liste de répartition, installation, période des événements, page du détail. */
export interface CriteresRapport {
  readonly formulaireId: string;
  readonly champ: string;
  readonly installationId: string;
  readonly debut: string;
  readonly fin: string;
  readonly page: number;
}

/** Nombre d'événements pour une valeur du champ (identifiant de la valeur) ; null : champ non renseigné. */
export interface CompteValeur {
  readonly valeur: string | null;
  readonly nombre: number;
}

/** Ligne du détail : moment, installation, valeur du champ, patient par son identifiant technique (aucun nom). */
export interface EvenementRapporte {
  readonly evenement: string;
  readonly patientId: string;
  readonly installationId: string;
  readonly moment: string;
  readonly valeur: string | null;
}

export interface RapportEvenements {
  readonly total: number;
  readonly repartition: readonly CompteValeur[];
  readonly elements: readonly EvenementRapporte[];
  readonly page: number;
  readonly totalPages: number;
}
