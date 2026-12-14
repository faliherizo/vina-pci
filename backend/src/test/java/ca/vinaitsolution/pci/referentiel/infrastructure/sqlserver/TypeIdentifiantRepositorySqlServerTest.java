package ca.vinaitsolution.pci.referentiel.infrastructure.sqlserver;

import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.referentiel.doublure.TypeIdentifiantRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat d'écriture des types d'identifiant exécuté sur SQL Server (ST-70 c). */
class TypeIdentifiantRepositorySqlServerTest extends IntegrationSqlServer implements TypeIdentifiantRepositoryContrat {

    @Autowired
    private TypeIdentifiantRepository repository;

    @Override
    public TypeIdentifiantRepository repository() {
        return repository;
    }
}
