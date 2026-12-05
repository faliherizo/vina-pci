package ca.vinaitsolution.pci.precaution.application.vue;

/** Issue de la reprise d'une précaution (ST-48) : créée, ou doublon d'une précaution déjà présente (même patient, type et début). */
public record IssueReprisePrecautionVue(boolean estDoublon) {

    public static final IssueReprisePrecautionVue REPRISE = new IssueReprisePrecautionVue(false);
    public static final IssueReprisePrecautionVue DOUBLON = new IssueReprisePrecautionVue(true);
}
