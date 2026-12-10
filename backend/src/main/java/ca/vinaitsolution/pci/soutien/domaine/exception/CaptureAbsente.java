package ca.vinaitsolution.pci.soutien.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Le billet n'a pas de capture d'écran. */
public class CaptureAbsente extends RessourceIntrouvable {

    public static final String CODE = "soutien.capture-absente";

    public CaptureAbsente() {
        super(CODE);
    }
}
