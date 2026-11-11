package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un connecteur désactivé refuse tout message. */
public class ConnecteurDesactive extends RegleMetierViolee {

    public static final String CODE = "integration.connecteur.desactive";

    public ConnecteurDesactive() {
        super(CODE);
    }
}
