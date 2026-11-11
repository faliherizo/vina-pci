package ca.vinaitsolution.pci.organisation.infrastructure;

import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import ca.vinaitsolution.pci.organisation.doublure.ParametresOrganisationContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class ParametresOrganisationAdaptateurTest extends IntegrationPostgres implements ParametresOrganisationContrat {

    @Autowired
    private ParametresOrganisationRepository parametres;

    @Override
    public ParametresOrganisationRepository parametres() {
        return parametres;
    }
}
