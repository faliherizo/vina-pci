package ca.vinaitsolution.pci.extraction.domaine.valeur;

/**
 * Manière dont un compte ODBC s'authentifie (ADR 0064) : mot de passe généré par la plateforme et remis une fois, ou identité
 * Entra ID existante de l'organisme, sans aucun secret détenu par la plateforme (ST-77).
 */
public enum ModeCompteOdbc {
    MOT_DE_PASSE,
    ENTRA
}
