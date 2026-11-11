package ca.vinaitsolution.pci.precaution.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Une précaution levée est définitive tant qu'aucune transition n'est configurée (MT-06) : ST-04, règle 3. */
public class PrecautionDejaLevee extends RegleMetierViolee {

    public static final String CODE = "precaution.deja-levee";

    public PrecautionDejaLevee() {
        super(CODE);
    }
}
