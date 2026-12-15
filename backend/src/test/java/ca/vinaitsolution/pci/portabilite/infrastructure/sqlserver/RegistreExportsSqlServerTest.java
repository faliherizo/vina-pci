package ca.vinaitsolution.pci.portabilite.infrastructure.sqlserver;

import ca.vinaitsolution.pci.portabilite.application.port.ExportLecture;
import ca.vinaitsolution.pci.portabilite.domaine.port.RegistreExportsRepository;
import ca.vinaitsolution.pci.portabilite.doublure.RegistreExportsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du registre des exports sur SQL Server (ST-70 d), sous la politique d'isolation. */
class RegistreExportsSqlServerTest extends IntegrationSqlServer implements RegistreExportsContrat {

    @Autowired
    private RegistreExportsRepository registre;

    @Autowired
    private ExportLecture lecture;

    @Override
    public RegistreExportsRepository registre() {
        return registre;
    }

    @Override
    public ExportLecture lecture() {
        return lecture;
    }
}
