package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Seul un cas déclaré et sans décision se corrige (règle 8). */
public class CasNonModifiable extends RegleMetierViolee {

    public static final String CODE = "surveillance.cas.non-modifiable";

    public CasNonModifiable() {
        super(CODE);
    }
}
