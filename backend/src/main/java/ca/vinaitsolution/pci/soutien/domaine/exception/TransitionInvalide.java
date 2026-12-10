package ca.vinaitsolution.pci.soutien.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Le billet ne peut pas passer à ce statut depuis son statut actuel. */
public class TransitionInvalide extends ConflitMetier {

    public static final String CODE = "soutien.transition-invalide";

    public TransitionInvalide() {
        super(CODE);
    }
}
