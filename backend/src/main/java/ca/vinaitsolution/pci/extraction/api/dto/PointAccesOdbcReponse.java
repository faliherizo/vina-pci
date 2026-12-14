package ca.vinaitsolution.pci.extraction.api.dto;

/** Paramètres à saisir dans le pilote ODBC (ST-74, CA-4) : le schéma lisible est toujours {@code rapports}. */
public record PointAccesOdbcReponse(String hote, int port, String base, String schema) {
}
