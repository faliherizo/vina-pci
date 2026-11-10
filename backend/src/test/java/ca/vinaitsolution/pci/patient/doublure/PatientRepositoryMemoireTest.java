package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;

class PatientRepositoryMemoireTest implements PatientRepositoryContrat {

    private final PatientRepositoryMemoire repository = new PatientRepositoryMemoire();

    @Override
    public PatientRepository repository() {
        return repository;
    }
}
