package ca.vinaitsolution.pci.extraction.application.vue;

/** Hôte, port et base à saisir dans le pilote ODBC (ST-74, CA-4) ; le schéma lisible est toujours {@code rapports}. */
public record PointAccesOdbcVue(String hote, int port, String base) {
}
