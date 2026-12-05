/** Longueur de la référence courte d'un dossier : assez pour distinguer les dossiers réunis d'une même fiche. */
const LONGUEUR_REFERENCE = 8;

/**
 * Vrai si la donnée vient d'un autre dossier que celui consulté, donc d'un dossier qu'il a absorbé (vue consolidée, ST-38 b,
 * ADR 0047) : elle se lit ici mais se modifie depuis la fiche de son dossier d'origine.
 */
export function estDossierAbsorbe(consulte: string, origine: string): boolean {
  return origine !== consulte;
}

/** Référence courte d'un dossier : début de son identifiant technique, jamais une valeur d'identifiant du patient. */
export function referenceDossier(dossier: string): string {
  return dossier.slice(0, LONGUEUR_REFERENCE).toUpperCase();
}
