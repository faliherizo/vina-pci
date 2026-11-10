export interface PatientResumeDto {
  readonly id: string;
  readonly nom: string;
  readonly prenom: string;
  readonly dateNaissance: string;
  readonly etatIdentite: string;
}

export interface IdentifiantMasqueDto {
  readonly id: string;
  readonly typeIdentifiantId: string;
  readonly installationId: string | null;
  readonly valeurMasquee: string;
}

export interface PatientDto extends PatientResumeDto {
  readonly identifiants: readonly IdentifiantMasqueDto[];
}

export interface PagePatientsDto {
  readonly elements: readonly PatientResumeDto[];
  readonly page: number;
  readonly taille: number;
  readonly total: number;
  readonly totalPages: number;
}

export interface ValeurDemasqueeDto {
  readonly valeur: string;
}
