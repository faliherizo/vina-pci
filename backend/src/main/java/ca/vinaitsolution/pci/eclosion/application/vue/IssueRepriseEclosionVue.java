package ca.vinaitsolution.pci.eclosion.application.vue;

/** Issue de la reprise d'une éclosion (ST-50) : créée, ou doublon d'une éclosion déjà présente (même numéro et même début). */
public record IssueRepriseEclosionVue(boolean estDoublon) {

    public static final IssueRepriseEclosionVue REPRISE = new IssueRepriseEclosionVue(false);
    public static final IssueRepriseEclosionVue DOUBLON = new IssueRepriseEclosionVue(true);
}
