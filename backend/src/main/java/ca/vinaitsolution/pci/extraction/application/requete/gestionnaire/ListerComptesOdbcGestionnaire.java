package ca.vinaitsolution.pci.extraction.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.vue.ComptesOdbcVue;
import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondComptesOdbcAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;

/** Comptes ODBC actifs du tenant et point d'accès à saisir dans le pilote (ST-74, CA-2 et CA-4). */
public class ListerComptesOdbcGestionnaire {

    private final ComptesOdbcLecture lecture;
    private final PointAccesOdbcVue pointAcces;
    private final ModesComptesOdbc modes;

    public ListerComptesOdbcGestionnaire(ComptesOdbcLecture lecture, PointAccesOdbcVue pointAcces, ModesComptesOdbc modes) {
        this.lecture = lecture;
        this.pointAcces = pointAcces;
        this.modes = modes;
    }

    @ReferentielBorne
    public ComptesOdbcVue traiter(ListerComptesOdbcRequete requete) {
        return new ComptesOdbcVue(lecture.actifs(requete.locataire()), pointAcces, PlafondComptesOdbcAtteint.MAXIMUM, modes.offerts());
    }
}
