package ca.vinaitsolution.pci.referentiel.doublure;

import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;

class TypeIdentifiantRepositoryMemoireTest implements TypeIdentifiantRepositoryContrat {

    private final TypeIdentifiantRepositoryMemoire repository = new TypeIdentifiantRepositoryMemoire();

    @Override
    public TypeIdentifiantRepository repository() {
        return repository;
    }
}
