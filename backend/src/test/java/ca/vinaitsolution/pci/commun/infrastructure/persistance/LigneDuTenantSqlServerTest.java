package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

/** {@link LigneDuTenantContrat} sur SQL Server : {@code MERGE}, produit par Hibernate. */
class LigneDuTenantSqlServerTest extends IntegrationSqlServer implements LigneDuTenantContrat {

    @Autowired
    private EntityManager entites;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private PorteeLocataire portee;

    @Override
    public EntityManager entites() {
        return entites;
    }

    @Override
    public TransactionTemplate transaction() {
        return transaction;
    }

    @Override
    public PorteeLocataire portee() {
        return portee;
    }
}
