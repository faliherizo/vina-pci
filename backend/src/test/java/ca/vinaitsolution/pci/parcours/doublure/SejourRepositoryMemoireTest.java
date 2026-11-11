package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;

class SejourRepositoryMemoireTest implements SejourRepositoryContrat {

    private final SejourRepositoryMemoire memoire = new SejourRepositoryMemoire();

    @Override
    public SejourRepository sejours() {
        return memoire;
    }
}
