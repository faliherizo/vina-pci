package ca.vinaitsolution.pci.surveillance.application.vue;

/** Issue de la reprise d'un cas (ST-49) : créé, ou doublon d'un cas déjà présent (même patient, programme et début). */
public record IssueRepriseCasVue(boolean estDoublon) {

    public static final IssueRepriseCasVue REPRISE = new IssueRepriseCasVue(false);
    public static final IssueRepriseCasVue DOUBLON = new IssueRepriseCasVue(true);
}
