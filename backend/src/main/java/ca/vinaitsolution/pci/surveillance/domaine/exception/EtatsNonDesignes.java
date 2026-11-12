package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Les règles du workflow exigent un catalogue des états désigné. */
public class EtatsNonDesignes extends RegleMetierViolee {

    public static final String CODE = "surveillance.workflow.etats-non-designes";

    public EtatsNonDesignes() {
        super(CODE);
    }
}
