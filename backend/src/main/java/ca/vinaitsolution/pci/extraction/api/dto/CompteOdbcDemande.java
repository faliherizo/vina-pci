package ca.vinaitsolution.pci.extraction.api.dto;

/** Création d'un compte ODBC (ST-74) : libellé obligatoire, 1 à 80 caractères (« Power BI de la direction »). */
public record CompteOdbcDemande(String libelle) {
}
