package ca.vinaitsolution.pci.retention.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/** Demande de disposition déjà approuvée et exécutée (409). */
public class DispositionDejaApprouvee extends ConflitMetier {

    public DispositionDejaApprouvee() {
        super("retention.disposition.deja-approuvee");
    }
}
