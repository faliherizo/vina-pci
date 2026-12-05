package ca.vinaitsolution.pci.alerte.application.vue;

/** Issue de la reprise d'un portage (ST-47) : créé, ou doublon d'un portage déjà présent (même patient, même agent, même début). */
public record IssueReprisePortageVue(boolean estDoublon) {

    public static final IssueReprisePortageVue REPRIS = new IssueReprisePortageVue(false);
    public static final IssueReprisePortageVue DOUBLON = new IssueReprisePortageVue(true);
}
