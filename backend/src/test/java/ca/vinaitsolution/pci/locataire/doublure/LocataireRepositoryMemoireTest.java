package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;

class LocataireRepositoryMemoireTest implements LocataireRepositoryContrat {

    private final LocataireRepositoryMemoire memoire = new LocataireRepositoryMemoire();

    @Override
    public LocataireRepository locataires() {
        return memoire;
    }
}
