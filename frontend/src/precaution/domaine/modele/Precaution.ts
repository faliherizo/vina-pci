import type { OrigineReprise } from "../../../commun/domaine/modele/OrigineReprise";
/**
 * Précaution d'un patient (ST-04) ; `levee` nulle : active. Valeurs du tenant désignées par leur identifiant ; `patientId` : dossier
 * d'origine (vue consolidée, ST-38 b).
 */
export interface Precaution {
  readonly id: string;
  readonly patientId: string;
  readonly installationId: string;
  readonly typeId: string;
  readonly motifId: string;
  readonly debut: string;
  readonly levee: { readonly fin: string; readonly motifLeveeId: string } | null;
  /** Notes et prélèvement d'origine d'une précaution reprise du système maison (ST-54) ; null sinon. */
  readonly origine: OrigineReprise | null;
}

export interface PagePrecautions {
  readonly elements: readonly Precaution[];
  readonly page: number;
  readonly totalPages: number;
}

/** Saisie d'une déclaration ; une valeur vide est refusée par l'API sur son champ. */
export interface NouvellePrecaution {
  readonly installationId: string;
  readonly typeId: string;
  readonly motifId: string;
  readonly debut: string;
}

export interface LeveePrecaution {
  readonly fin: string;
  readonly motifLevee: string;
}

export interface ValeurPrecaution {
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

/** Catalogues désignés (`null` : aucun), catalogues à désigner et valeurs des catalogues désignés. */
export interface ParametresPrecaution {
  readonly catalogueTypesId: string | null;
  readonly catalogueMotifsId: string | null;
  readonly catalogueMotifsLeveeId: string | null;
  readonly catalogues: readonly CatalogueDisponible[];
  readonly types: readonly ValeurPrecaution[];
  readonly motifs: readonly ValeurPrecaution[];
  readonly motifsLevee: readonly ValeurPrecaution[];
}

export type DesignationPrecaution = Pick<ParametresPrecaution, "catalogueTypesId" | "catalogueMotifsId" | "catalogueMotifsLeveeId">;

export interface InstallationGeree {
  readonly id: string;
  readonly code: string;
  readonly nom: string;
}
