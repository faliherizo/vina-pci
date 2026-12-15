package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.doublure.ComptesOdbcContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Le contrat des comptes ODBC exécuté contre les procédures de gestion de SQL Server, avec le rôle applicatif réel (ST-70 d). */
class ComptesOdbcSqlServerTest extends IntegrationSqlServer implements ComptesOdbcContrat {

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
