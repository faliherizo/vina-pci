package ca.vinaitsolution.pci.soutien.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Un billet fermé ne reçoit plus de message ni de reclassement. */
public class BilletFerme extends ConflitMetier {

    public static final String CODE = "soutien.billet-ferme";

    public BilletFerme() {
        super(CODE);
    }
}
