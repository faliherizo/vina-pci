package ca.vinaitsolution.pci.extraction.infrastructure;

import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.doublure.ComptesOdbcContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Le contrat des comptes ODBC exécuté contre les fonctions de gestion de PostgreSQL, avec le rôle applicatif réel (ST-74). */
class ComptesOdbcAdaptateurTest extends IntegrationPostgres implements ComptesOdbcContrat {

    @Autowired
    private ComptesOdbc comptes;

    @Autowired
    private ComptesOdbcLecture lecture;

    @Override
    public ComptesOdbc comptes() {
        return comptes;
    }

    @Override
    public ComptesOdbcLecture lecture() {
        return lecture;
    }
}
