package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Événement ADT non traité par ce connecteur. */
public class EvenementNonPrisEnCharge extends RegleMetierViolee {

    public static final String CODE = "integration.evenement-non-pris-en-charge";

    public EvenementNonPrisEnCharge() {
        super(CODE);
    }
}
