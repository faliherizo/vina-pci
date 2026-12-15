package ca.vinaitsolution.pci.integration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.integration.application.port.LotMigrationLecture;
import ca.vinaitsolution.pci.integration.domaine.port.LotMigrationRepository;
import ca.vinaitsolution.pci.integration.doublure.LotMigrationContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link LotMigrationContrat} sur SQL Server (ST-70 d) : rapports de lots, causes de rejet en JSON (ISJSON). */
class LotMigrationSqlServerTest extends IntegrationSqlServer implements LotMigrationContrat {

    @Autowired
    private LotMigrationRepository lots;

    @Autowired
    private LotMigrationLecture lecture;

    @Override
    public LotMigrationRepository lots() {
        return lots;
    }

    @Override
    public LotMigrationLecture lecture() {
        return lecture;
    }
}
