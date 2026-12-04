package ca.vinaitsolution.pci.patient.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un dossier ne fusionne pas avec lui-même. */
public class FusionImpossible extends RegleMetierViolee {

    public static final String CODE = "patient.fusion.meme-dossier";

    public FusionImpossible() {
        super(CODE);
    }
}
