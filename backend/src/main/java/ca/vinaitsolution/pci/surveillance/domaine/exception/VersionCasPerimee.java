package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le cas a changé depuis sa lecture : décision ou correction refusée (CA-4). */
public class VersionCasPerimee extends ConflitMetier {

    public static final String CODE = "surveillance.cas.version-perimee";

    public VersionCasPerimee() {
        super(CODE);
    }
}
