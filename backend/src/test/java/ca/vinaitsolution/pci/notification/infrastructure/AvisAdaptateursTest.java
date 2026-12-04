package ca.vinaitsolution.pci.notification.infrastructure;

import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.doublure.AvisContrat;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Adaptateurs Spring Data des avis sur PostgreSQL réel, sous RLS (ST-32). */
class AvisAdaptateursTest extends IntegrationPostgres implements AvisContrat {

    @Autowired
    private AvisRepository avis;

    @Autowired
    private LecturesAvisRepository lectures;

    @Autowired
    private AvisLecture lecture;

    @Override
    public AvisRepository avis() {
        return avis;
    }

    @Override
    public LecturesAvisRepository lectures() {
        return lectures;
    }

    @Override
    public AvisLecture lecture() {
        return lecture;
    }
}
