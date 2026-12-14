package ca.vinaitsolution.pci.extraction.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.vue.ComptesOdbcVue;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;

/** Comptes ODBC actifs du tenant et point d'accès à saisir dans le pilote (ST-74, CA-2 et CA-4). */
public class ListerComptesOdbcGestionnaire {

    private final ComptesOdbcLecture lecture;
    private final PointAccesOdbcVue pointAcces;

    public ListerComptesOdbcGestionnaire(ComptesOdbcLecture lecture, PointAccesOdbcVue pointAcces) {
        this.lecture = lecture;
        this.pointAcces = pointAcces;
    }

    @ReferentielBorne
    public ComptesOdbcVue traiter(ListerComptesOdbcRequete requete) {
        return new ComptesOdbcVue(lecture.actifs(requete.locataire()), pointAcces, PlafondComptesOdbcAtteint.MAXIMUM);
    }
}
