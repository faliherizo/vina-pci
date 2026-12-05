package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une clé révoquée ne se révoque plus. */
public class CleExtractionDejaRevoquee extends RegleMetierViolee {

    public static final String CODE = "extraction.cle-deja-revoquee";

    public CleExtractionDejaRevoquee() {
        super(CODE);
    }
}
