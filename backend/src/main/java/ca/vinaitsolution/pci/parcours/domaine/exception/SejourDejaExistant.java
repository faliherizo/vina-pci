package ca.vinaitsolution.pci.parcours.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Un séjour de ce numéro de visite existe déjà dans l'installation. */
public class SejourDejaExistant extends ConflitMetier {

    public static final String CODE = "parcours.sejour.deja-existant";

    public SejourDejaExistant() {
        super(CODE);
    }
}
