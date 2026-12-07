/** Origine reçue de l'API (ST-54) : objet absent ou nul pour une donnée saisie dans la plateforme. */
export interface OrigineRepriseDto {
  readonly notes?: string | null;
  readonly prelevementLe?: string | null;
  readonly resultat?: string | null;
}
