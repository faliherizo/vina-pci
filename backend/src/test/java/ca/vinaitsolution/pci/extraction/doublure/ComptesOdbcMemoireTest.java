package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;

/** Le contrat des comptes ODBC exécuté contre la doublure en mémoire. */
class ComptesOdbcMemoireTest implements ComptesOdbcContrat {

    private final ComptesOdbcMemoire memoire = new ComptesOdbcMemoire();

    @Override
    public ComptesOdbc comptes() {
        return memoire;
    }

    @Override
    public ComptesOdbcLecture lecture() {
        return memoire;
    }
}
