package ca.vinaitsolution.pci.referentiel.infrastructure.sqlserver;

import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.doublure.CataloguesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat d'écriture des catalogues (unicité, index filtré des correspondances, fermeture conditionnelle) exécuté sur SQL Server (ST-70 c). */
class CataloguesSqlServerTest extends IntegrationSqlServer implements CataloguesContrat {

    @Autowired
    private CatalogueRepository catalogues;

    @Autowired
    private ValeurCatalogueRepository valeurs;

    @Autowired
    private CorrespondanceRepository correspondances;

    @Override
    public CatalogueRepository catalogues() {
        return catalogues;
    }

    @Override
    public ValeurCatalogueRepository valeurs() {
        return valeurs;
    }

    @Override
    public CorrespondanceRepository correspondances() {
        return correspondances;
    }
}
