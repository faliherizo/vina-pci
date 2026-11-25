package ca.vinaitsolution.pci.evenement.infrastructure;

import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.doublure.AlertesComplicationContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la désignation contre Spring Data JPA et PostgreSQL réel, sous RLS (ADR 0009). */
class AlertesComplicationRepositoryAdaptateurTest extends IntegrationPostgres implements AlertesComplicationContrat {

    @Autowired
    private AlertesComplicationRepository alertes;

    @Override
    public AlertesComplicationRepository alertes() {
        return alertes;
    }
}
