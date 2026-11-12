package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Une autre écriture a modifié l'éclosion entre la lecture et l'enregistrement. */
public class EclosionModifieeEntreTemps extends ConflitMetier {

    public static final String CODE = "eclosion.modifiee-entre-temps";

    public EclosionModifieeEntreTemps() {
        super(CODE);
    }
}
