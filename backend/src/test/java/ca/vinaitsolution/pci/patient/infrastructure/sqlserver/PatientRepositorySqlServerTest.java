package ca.vinaitsolution.pci.patient.infrastructure.sqlserver;

import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.doublure.PatientRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du port PatientRepository sur SQL Server (ST-70 d) : unicité des valeurs par index filtré. */
class PatientRepositorySqlServerTest extends IntegrationSqlServer implements PatientRepositoryContrat {

    @Autowired
    private PatientRepository repository;

    @Override
    public PatientRepository repository() {
        return repository;
    }
}
