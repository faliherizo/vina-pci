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
