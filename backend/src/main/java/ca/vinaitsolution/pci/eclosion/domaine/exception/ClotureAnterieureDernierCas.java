package ca.vinaitsolution.pci.eclosion.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** La date de fin ne peut précéder le début du dernier cas rattaché (règle 3, CA-3). */
public class ClotureAnterieureDernierCas extends RegleMetierViolee {

    public static final String CODE = "eclosion.cloture.anterieure-dernier-cas";

    public ClotureAnterieureDernierCas() {
        super(CODE);
    }
}
