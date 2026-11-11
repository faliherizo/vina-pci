package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;

class IntegrationMemoireTest implements IntegrationRepositoryContrat {

    private final IntegrationMemoire memoire = new IntegrationMemoire();

    @Override
    public ConnecteurRepository connecteurs() {
        return memoire;
    }

    @Override
    public MessageRepository messages() {
        return memoire;
    }
}
