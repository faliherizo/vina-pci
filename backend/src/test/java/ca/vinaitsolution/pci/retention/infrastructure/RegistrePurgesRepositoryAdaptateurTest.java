package ca.vinaitsolution.pci.retention.infrastructure;

import ca.vinaitsolution.pci.retention.application.port.PurgeLecture;
import ca.vinaitsolution.pci.retention.domaine.port.RegistrePurgesRepository;
import ca.vinaitsolution.pci.retention.doublure.RegistrePurgesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du registre des purges contre Spring Data JPA et PostgreSQL (RLS forcée). */
class RegistrePurgesRepositoryAdaptateurTest extends IntegrationPostgres implements RegistrePurgesContrat {

    @Autowired
    private RegistrePurgesRepository registre;

    @Autowired
    private PurgeLecture lecture;

    @Override
    public RegistrePurgesRepository registre() {
        return registre;
    }

    @Override
    public PurgeLecture lecture() {
        return lecture;
    }
}
