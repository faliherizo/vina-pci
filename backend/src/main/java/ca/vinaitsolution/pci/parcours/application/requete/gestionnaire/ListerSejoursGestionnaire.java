package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.ListerSejoursRequete;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;

import java.util.List;

/** Séjours d'un patient ; un patient d'un autre tenant n'en a aucun (RLS, liste vide). */
public class ListerSejoursGestionnaire {

    private final SejourLecture lecture;

    public ListerSejoursGestionnaire(SejourLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<SejourVue> traiter(ListerSejoursRequete requete) {
        return lecture.sejoursDe(requete.locataire(), requete.patient());
    }
}
