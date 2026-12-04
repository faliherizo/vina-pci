package ca.vinaitsolution.pci.locataire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'avis serait publié moins de 24 heures avant le début de l'arrêt (gabarit SQ-EXI02, X-7.6). */
public class PreavisArretInsuffisant extends RegleMetierViolee {

    public static final String CODE = "locataire.arret.preavis-insuffisant";

    public PreavisArretInsuffisant() {
        super(CODE);
    }
}
