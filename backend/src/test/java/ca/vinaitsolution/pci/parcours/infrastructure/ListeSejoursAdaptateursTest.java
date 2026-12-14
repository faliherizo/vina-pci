package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.ListeSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link ListeSejoursContrat} sur PostgreSQL : HQL de la liste et JPQL du séjour en cours. */
class ListeSejoursAdaptateursTest extends IntegrationPostgres implements ListeSejoursContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private SejourLecture lecture;

    @Autowired
    private RepertoireSejours repertoire;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public SejourLecture lecture() {
        return lecture;
    }

    @Override
    public RepertoireSejours repertoire() {
        return repertoire;
    }
}
