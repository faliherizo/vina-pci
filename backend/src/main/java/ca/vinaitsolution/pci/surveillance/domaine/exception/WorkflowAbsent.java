package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Aucun workflow opérationnel (état initial, transitions, motifs) : aucune décision possible (règle 5). */
public class WorkflowAbsent extends RegleMetierViolee {

    public static final String CODE = "surveillance.cas.workflow-absent";

    public WorkflowAbsent() {
        super(CODE);
    }
}
