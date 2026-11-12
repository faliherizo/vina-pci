package ca.vinaitsolution.pci.evenement.infrastructure;

import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.doublure.EvenementRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des événements contre Spring Data JPA et PostgreSQL réel (ADR 0009). */
class EvenementRepositoryAdaptateurTest extends IntegrationPostgres implements EvenementRepositoryContrat {

    @Autowired
    private EvenementRepository evenements;

    @Autowired
    private EvenementLecture lecture;

    @Override
    public EvenementRepository evenements() {
        return evenements;
    }

    @Override
    public EvenementLecture lecture() {
        return lecture;
    }
}
