package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.doublure.RendezVousRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des rendez-vous (ST-51) contre Spring Data JPA / Hibernate et PostgreSQL réel, sous RLS (ADR 0009). */
class RendezVousAdaptateursTest extends IntegrationPostgres implements RendezVousRepositoryContrat {

    @Autowired
    private RendezVousRepository rendezVous;

    @Autowired
    private RendezVousLecture lecture;

    @Override
    public RendezVousRepository rendezVous() {
        return rendezVous;
    }

    @Override
    public RendezVousLecture lecture() {
        return lecture;
    }
}
