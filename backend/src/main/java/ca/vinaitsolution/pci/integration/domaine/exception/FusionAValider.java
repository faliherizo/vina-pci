package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une fusion de patients (A40) n'est jamais appliquée sans validation humaine. */
public class FusionAValider extends RegleMetierViolee {

    public static final String CODE = "integration.fusion-a-valider";

    public FusionAValider() {
        super(CODE);
    }
}
