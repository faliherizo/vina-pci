package ca.vinaitsolution.pci.integration.infrastructure;

import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.integration.doublure.IntegrationRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de l'intégration contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009). */
class IntegrationAdaptateursTest extends IntegrationPostgres implements IntegrationRepositoryContrat {

    @Autowired
    private ConnecteurRepository connecteurs;

    @Autowired
    private MessageRepository messages;

    @Override
    public ConnecteurRepository connecteurs() {
        return connecteurs;
    }

    @Override
    public MessageRepository messages() {
        return messages;
    }
}
