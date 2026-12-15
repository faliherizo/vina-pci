package ca.vinaitsolution.pci.configuration.infrastructure.sqlserver;

import ca.vinaitsolution.pci.configuration.domaine.port.ComplementAideRepository;
import ca.vinaitsolution.pci.configuration.doublure.ComplementAideRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des compléments d'aide sur SQL Server (ST-70 d) : blocs en JSON contrôlé par ISJSON. */
class ComplementAideSqlServerTest extends IntegrationSqlServer implements ComplementAideRepositoryContrat {

    @Autowired
    private ComplementAideRepository complements;

    @Override
    public ComplementAideRepository complements() {
        return complements;
    }
}
