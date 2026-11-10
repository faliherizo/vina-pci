package ca.vinaitsolution.pci.referentiel.infrastructure;

import ca.vinaitsolution.pci.referentiel.doublure.TypeIdentifiantRepositoryContrat;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Le même contrat que la doublure, contre PostgreSQL réel, rôle applicatif soumis à la RLS. */
class TypeIdentifiantRepositoryAdaptateurTest extends IntegrationPostgres implements TypeIdentifiantRepositoryContrat {

    @Autowired
    private TypeIdentifiantRepository repository;

    @Override
    public TypeIdentifiantRepository repository() {
        return repository;
    }
}
