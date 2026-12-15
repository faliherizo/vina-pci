package ca.vinaitsolution.pci.notification.infrastructure.sqlserver;

import ca.vinaitsolution.pci.notification.domaine.port.DestinatairesRepository;
import ca.vinaitsolution.pci.notification.doublure.DestinatairesRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des destinataires sur SQL Server (ST-70 d) ; la lecture d'un type retiré, propre au mappeur, est éprouvée sur PostgreSQL. */
class DestinatairesSqlServerTest extends IntegrationSqlServer implements DestinatairesRepositoryContrat {

    @Autowired
    private DestinatairesRepository destinataires;

    @Override
    public DestinatairesRepository destinataires() {
        return destinataires;
    }
}
