package ca.vinaitsolution.pci.retention.infrastructure;

import ca.vinaitsolution.pci.retention.application.port.DispositionLecture;
import ca.vinaitsolution.pci.retention.domaine.port.DispositionRepository;
import ca.vinaitsolution.pci.retention.doublure.DispositionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des demandes de disposition contre Spring Data JPA et PostgreSQL réel (RLS forcée, approbation par une autre personne). */
class DispositionRepositoryAdaptateurTest extends IntegrationPostgres implements DispositionRepositoryContrat {

    @Autowired
    private DispositionRepository dispositions;

    @Autowired
    private DispositionLecture lecture;

    @Override
    public DispositionRepository dispositions() {
        return dispositions;
    }

    @Override
    public DispositionLecture lecture() {
        return lecture;
    }
}
