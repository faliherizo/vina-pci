package ca.vinaitsolution.pci.referentiel.infrastructure;

import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.doublure.CatalogueLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de lecture des catalogues contre PostgreSQL réel, rôle applicatif soumis à la RLS (ST-70 c). */
class CatalogueLectureAdaptateurTest extends IntegrationPostgres implements CatalogueLectureContrat {

    @Autowired
    private CatalogueLecture lecture;

    @Autowired
    private CatalogueRepository catalogues;

    @Autowired
    private ValeurCatalogueRepository valeurs;

    @Autowired
    private CorrespondanceRepository correspondances;

    @Override
    public CatalogueLecture lecture() {
        return lecture;
    }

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
