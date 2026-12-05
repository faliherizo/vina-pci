package ca.vinaitsolution.pci.integration.api.dto;

/** Ligne rejetée d'une reprise (ST-47) : numéro dans le fichier (en-tête = 1) et code stable du motif. */
public record LigneRejeteeReponse(int ligne, String code) {
}
