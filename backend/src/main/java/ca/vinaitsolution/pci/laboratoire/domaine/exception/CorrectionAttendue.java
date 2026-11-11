package ca.vinaitsolution.pci.laboratoire.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Après un résultat final ou corrigé, seule une correction est acceptée. */
public class CorrectionAttendue extends RegleMetierViolee {

    public static final String CODE = "laboratoire.resultat.correction-attendue";

    public CorrectionAttendue() {
        super(CODE);
    }
}
