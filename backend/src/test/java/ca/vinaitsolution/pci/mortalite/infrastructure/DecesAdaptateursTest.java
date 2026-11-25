package ca.vinaitsolution.pci.mortalite.infrastructure;

import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.doublure.DecesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des décès contre Spring Data JPA / Hibernate et PostgreSQL réel, sous RLS. */
class DecesAdaptateursTest extends IntegrationPostgres implements DecesContrat {

    @Autowired
    private DecesRepository depot;

    @Autowired
    private RegistreDeces registre;

    @Override
    public DecesRepository depot() {
        return depot;
    }

    @Override
    public RegistreDeces registre() {
        return registre;
    }
}
