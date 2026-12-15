package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'installation n'offre pas ce mode de compte ODBC (ST-77, CA-3 et CA-4) : ENTRA exige Azure SQL, MOT_DE_PASSE en est exclu. */
public class ModeCompteOdbcNonOffert extends RegleMetierViolee {

    public static final String CODE = "extraction.compte-odbc-mode-non-offert";

    public ModeCompteOdbcNonOffert() {
        super(CODE);
    }
}
