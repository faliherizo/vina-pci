package ca.vinaitsolution.pci.identite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.identite.application.port.AccesLecture;
import ca.vinaitsolution.pci.identite.application.requete.ListerAttributionsRequete;
import ca.vinaitsolution.pci.identite.application.vue.AttributionVue;
import ca.vinaitsolution.pci.identite.domaine.exception.UtilisateurIntrouvable;

import java.util.List;

/** Attributions d'un utilisateur ; un utilisateur d'un autre tenant répond 404 (CA-3). */
public class ListerAttributionsGestionnaire {

    private final AccesLecture lecture;

    public ListerAttributionsGestionnaire(AccesLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<AttributionVue> traiter(ListerAttributionsRequete requete) {
        lecture.utilisateur(requete.locataire(), requete.utilisateur()).orElseThrow(UtilisateurIntrouvable::new);
        return lecture.attributions(requete.locataire(), requete.utilisateur());
    }
}
