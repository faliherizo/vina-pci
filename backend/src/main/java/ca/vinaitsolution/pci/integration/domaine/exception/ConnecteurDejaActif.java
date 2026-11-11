package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Seul un connecteur désactivé peut être réactivé. */
public class ConnecteurDejaActif extends RegleMetierViolee {

    public static final String CODE = "integration.connecteur.deja-actif";

    public ConnecteurDejaActif() {
        super(CODE);
    }
}
