package ca.vinaitsolution.pci.identite.doublure;

import ca.vinaitsolution.pci.identite.domaine.port.ParametresSessionRepository;

class ParametresSessionMemoireTest implements ParametresSessionContrat {

    private final ParametresSessionMemoire memoire = new ParametresSessionMemoire();

    @Override
    public ParametresSessionRepository parametres() {
        return memoire;
    }
}
