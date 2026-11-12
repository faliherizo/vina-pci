package ca.vinaitsolution.pci.alerte.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un portage levé ne se lève plus (règle 6). */
public class PortageDejaLeve extends RegleMetierViolee {

    public static final String CODE = "alerte.portage.deja-leve";

    public PortageDejaLeve() {
        super(CODE);
    }
}
