package ca.vinaitsolution.pci.configuration.infrastructure;

import ca.vinaitsolution.pci.configuration.domaine.port.ComplementAideRepository;
import ca.vinaitsolution.pci.configuration.doublure.ComplementAideRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des compléments d'aide contre Spring Data JPA et PostgreSQL réel (RLS forcée, blocs en JSONB). */
class ComplementAideRepositoryAdaptateurTest extends IntegrationPostgres implements ComplementAideRepositoryContrat {

    @Autowired
    private ComplementAideRepository complements;

    @Override
    public ComplementAideRepository complements() {
        return complements;
    }
}
