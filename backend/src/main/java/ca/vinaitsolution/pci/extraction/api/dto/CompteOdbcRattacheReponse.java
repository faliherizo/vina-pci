package ca.vinaitsolution.pci.extraction.api.dto;

/** Compte ODBC rattaché à une identité Entra ID (ST-77) : son nom de connexion est l'identité ; aucun secret n'est rendu. */
public record CompteOdbcRattacheReponse(String nom) {
}
