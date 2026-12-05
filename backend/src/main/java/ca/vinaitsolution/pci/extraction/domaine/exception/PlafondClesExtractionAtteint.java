package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une personne détient au plus {@code CleExtraction.ACTIVES_MAXIMALES} clés actives (OWASP API4) : en révoquer une avant d'en émettre. */
public class PlafondClesExtractionAtteint extends RegleMetierViolee {

    public static final String CODE = "extraction.plafond-cles";

    public PlafondClesExtractionAtteint() {
        super(CODE);
    }
}
