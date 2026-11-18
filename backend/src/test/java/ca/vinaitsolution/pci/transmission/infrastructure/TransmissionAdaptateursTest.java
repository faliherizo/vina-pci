package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la boîte d'envoi et du déclencheur contre Spring Data JPA et PostgreSQL (RLS forcée, lot verrouillé). */
class TransmissionAdaptateursTest extends IntegrationPostgres implements TransmissionContrat {

    @Autowired
    private TransmissionRepository transmissions;

    @Autowired
    private TransmissionLecture lecture;

    @Autowired
    private DesignationRepository designations;

    @Override
    public TransmissionRepository transmissions() {
        return transmissions;
    }

    @Override
    public TransmissionLecture lecture() {
        return lecture;
    }

    @Override
    public DesignationRepository designations() {
        return designations;
    }
}
