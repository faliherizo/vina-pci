package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un tenant détient au plus {@value #MAXIMUM} comptes ODBC actifs (OWASP API4) : en révoquer un avant d'en créer un autre. */
public class PlafondComptesOdbcAtteint extends RegleMetierViolee {

    public static final String CODE = "extraction.plafond-comptes-odbc";
    public static final int MAXIMUM = 5;

    public PlafondComptesOdbcAtteint() {
        super(CODE);
    }
}
