package ca.vinaitsolution.pci.audit.infrastructure.sqlserver;

import ca.vinaitsolution.pci.audit.application.port.JournalConfigurationLecture;
import ca.vinaitsolution.pci.audit.domaine.port.JournalConfigurationRepository;
import ca.vinaitsolution.pci.audit.doublure.JournalConfigurationContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Contrat du journal de configuration sur SQL Server (ST-70 c) : tête créée sans conflit par la clause de Hibernate, verrouillée,
 * entrées chaînées, filtres de lecture et préfixe de famille.
 */
class JournalConfigurationSqlServerTest extends IntegrationSqlServer implements JournalConfigurationContrat {

    @Autowired
    private JournalConfigurationRepository journal;

    @Autowired
    private JournalConfigurationLecture lecture;

    @Autowired
    private TransactionTemplate transaction;

    @Override
    public JournalConfigurationRepository journal() {
        return journal;
    }

    @Override
    public JournalConfigurationLecture lecture() {
        return lecture;
    }

    @Override
    public void ecrire(Runnable ecriture) {
        transaction.executeWithoutResult(etat -> ecriture.run());
    }
}
