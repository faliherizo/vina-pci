package ca.vinaitsolution.pci.integration.api.dto;

import java.util.Map;

/**
 * Description d'un fichier de reprise (ST-47) : séparateur d'un caractère, colonne de chaque donnée par son code ({@code IDENTIFIANT},
 * {@code AGENT}, {@code DEBUT}, {@code FIN}, {@code MOTIF_FIN}) et format des dates ; une valeur absente prend celle du gabarit.
 */
public record DescriptionRepriseDemande(String separateur, Map<String, String> colonnes, String formatDate) {
}
