package ca.vinaitsolution.pci.integration.application.vue;

/** Ligne rejetée d'une reprise (ST-47, CA-5) : numéro dans le fichier et code stable du motif, jamais une valeur du fichier. */
public record LigneRejeteeVue(int ligne, String code) {
}
