package ca.vinaitsolution.pci.integration.api.dto;

import java.util.Map;

/**
 * Description d'un fichier de reprise (ST-47 à ST-50) : séparateur d'un caractère, colonne de chaque donnée par son code — portages :
 * {@code IDENTIFIANT}, {@code AGENT}, {@code DEBUT}, {@code FIN}, {@code MOTIF_FIN} ; précautions : {@code IDENTIFIANT},
 * {@code INSTALLATION}, {@code TYPE}, {@code MOTIF}, {@code DEBUT}, {@code FIN}, {@code MOTIF_LEVEE} ; cas (ST-49) : {@code IDENTIFIANT},
 * {@code INSTALLATION}, {@code PROGRAMME}, {@code ETAT}, {@code DEBUT} ; éclosions (ST-50) : {@code NUMERO}, {@code INSTALLATIONS},
 * {@code CATEGORIE}, {@code AGENT}, {@code MESURES}, {@code DEBUT}, {@code CLOTURE} — et format des dates ; une valeur
 * absente prend celle du gabarit de la nature.
 */
public record DescriptionRepriseDemande(String separateur, Map<String, String> colonnes, String formatDate) {
}
