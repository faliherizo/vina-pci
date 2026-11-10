package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.doublure.PatientRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class PatientRepositoryAdaptateurTest extends IntegrationPostgres implements PatientRepositoryContrat {

    @Autowired
    private PatientRepository repository;

    @Override
    public PatientRepository repository() {
        return repository;
    }
}
