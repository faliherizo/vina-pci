package ca.vinaitsolution.pci.referentiel.infrastructure.sqlserver;

import ca.vinaitsolution.pci.referentiel.domaine.port.DesignationCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.doublure.DesignationsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des désignations de catalogues exécuté sur SQL Server (ST-70 c). */
class DesignationsSqlServerTest extends IntegrationSqlServer implements DesignationsContrat {

    @Autowired
    private DesignationCatalogueRepository designations;

    @Autowired
    private CatalogueRepository catalogues;

    @Override
    public DesignationCatalogueRepository designations() {
        return designations;
    }

    @Override
    public CatalogueRepository catalogues() {
        return catalogues;
    }
}
