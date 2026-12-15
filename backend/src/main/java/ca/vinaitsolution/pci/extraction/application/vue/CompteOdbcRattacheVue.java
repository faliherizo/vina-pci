package ca.vinaitsolution.pci.extraction.application.vue;

/**
 * Compte ODBC rattaché à une identité Entra ID (ST-77) : aucun secret à remettre. {@code valeur} est l'identité, objet de l'entrée du
 * journal de configuration (MT-05).
 */
public record CompteOdbcRattacheVue(String valeur) {
}
