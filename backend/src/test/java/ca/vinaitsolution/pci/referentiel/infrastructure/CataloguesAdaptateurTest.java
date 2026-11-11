package ca.vinaitsolution.pci.referentiel.infrastructure;

import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.doublure.CataloguesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

class CataloguesAdaptateurTest extends IntegrationPostgres implements CataloguesContrat {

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
