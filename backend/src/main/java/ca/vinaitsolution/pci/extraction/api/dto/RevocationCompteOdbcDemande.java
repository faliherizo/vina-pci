package ca.vinaitsolution.pci.extraction.api.dto;

/**
 * Révocation d'un compte ODBC (ST-74, ST-77) : le nom voyage dans le corps et non dans l'URL, car celui d'un compte ENTRA est l'adresse
 * professionnelle d'une personne, qu'aucun journal d'accès ne doit retenir.
 */
public record RevocationCompteOdbcDemande(String nom) {
}
