package ca.vinaitsolution.pci.alerte.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une alerte accusée ne s'accuse plus (règle 7). */
public class AlerteDejaAccusee extends RegleMetierViolee {

    public static final String CODE = "alerte.deja-accusee";

    public AlerteDejaAccusee() {
        super(CODE);
    }
}
