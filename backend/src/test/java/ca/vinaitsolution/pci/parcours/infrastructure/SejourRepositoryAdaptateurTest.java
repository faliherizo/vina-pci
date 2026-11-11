package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.SejourRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des séjours contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009). */
class SejourRepositoryAdaptateurTest extends IntegrationPostgres implements SejourRepositoryContrat {

    @Autowired
    private SejourRepository sejours;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }
}
