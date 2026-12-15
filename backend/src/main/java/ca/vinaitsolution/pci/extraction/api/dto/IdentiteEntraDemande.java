package ca.vinaitsolution.pci.extraction.api.dto;

/**
 * Rattachement d'une identité Entra ID comme compte ODBC (ST-77) : nom d'utilisateur principal de l'analyste
 * (« analyste@organisme.ca ») et libellé de 1 à 80 caractères.
 */
public record IdentiteEntraDemande(String identite, String libelle) {
}
