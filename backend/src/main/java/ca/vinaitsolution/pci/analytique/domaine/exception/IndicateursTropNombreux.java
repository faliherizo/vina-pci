package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un tenant compte au plus {@code IndicateurRepository.MAXIMUM} indicateurs (référentiel borné, API4). */
public class IndicateursTropNombreux extends RegleMetierViolee {

    public static final String CODE = "analytique.indicateur.trop-nombreux";

    public IndicateursTropNombreux() {
        super(CODE);
    }
}
