package ca.vinaitsolution.pci.audit.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** La période compte trop de consultations pour un dossier de preuves : la réduire (MT-09 c). */
public class DossierPreuvesTropVolumineux extends RegleMetierViolee {

    public static final String CODE = "audit.preuves.trop-volumineux";

    public DossierPreuvesTropVolumineux() {
        super(CODE);
    }
}
