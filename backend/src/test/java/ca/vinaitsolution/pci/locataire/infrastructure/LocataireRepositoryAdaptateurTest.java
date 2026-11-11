package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.doublure.LocataireRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class LocataireRepositoryAdaptateurTest extends IntegrationPostgres implements LocataireRepositoryContrat {

    @Autowired
    private LocataireRepository locataires;

    @Override
    public LocataireRepository locataires() {
        return locataires;
    }
}
