package ca.vinaitsolution.pci.integration.api.dto;

import java.util.Map;

/**
 * Description d'un fichier de reprise (ST-47, ST-48) : séparateur d'un caractère, colonne de chaque donnée par son code — portages :
 * {@code IDENTIFIANT}, {@code AGENT}, {@code DEBUT}, {@code FIN}, {@code MOTIF_FIN} ; précautions : {@code IDENTIFIANT},
 * {@code INSTALLATION}, {@code TYPE}, {@code MOTIF}, {@code DEBUT}, {@code FIN}, {@code MOTIF_LEVEE} — et format des dates ; une valeur
 * absente prend celle du gabarit de la nature.
 */
public record DescriptionRepriseDemande(String separateur, Map<String, String> colonnes, String formatDate) {
}
