package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** L'avis d'arrêt est déjà retiré. */
public class AvisArretDejaRetire extends ConflitMetier {

    public static final String CODE = "locataire.arret.deja-retire";

    public AvisArretDejaRetire() {
        super(CODE);
    }
}
