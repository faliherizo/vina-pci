export type EtatIdentite = "PROVISOIRE" | "CONFIRMEE" | "FUSIONNEE";

export interface PatientResume {
  readonly id: string;
  readonly nom: string;
  readonly prenom: string;
  readonly dateNaissance: string;
  readonly etatIdentite: EtatIdentite;
}

/** Identifiant affiché masqué ; la valeur en clair n'est jamais conservée dans le modèle. */
export interface IdentifiantMasque {
  readonly id: string;
  readonly typeIdentifiantId: string;
  readonly valeurMasquee: string;
}

export interface FichePatient extends PatientResume {
  readonly identifiants: readonly IdentifiantMasque[];
}

export interface PagePatients {
  readonly elements: readonly PatientResume[];
  readonly page: number;
  readonly totalPages: number;
}

/** Libellés d'un type d'identifiant, par langue, tels que configurés par le tenant. */
export interface LibellesType {
  readonly id: string;
  readonly libelles: Readonly<Record<string, string>>;
}

/** Libellé dans la langue demandée, à défaut en français, à défaut absent (type retiré). */
export function libelleType(types: readonly LibellesType[], id: string, langue: string): string | undefined {
  const type = types.find((candidat) => candidat.id === id);
  return type?.libelles[langue] ?? type?.libelles["fr-CA"];
}

export interface CriteresRecherche {
  readonly nom: string;
  readonly dateNaissance: string;
  readonly page: number;
}
