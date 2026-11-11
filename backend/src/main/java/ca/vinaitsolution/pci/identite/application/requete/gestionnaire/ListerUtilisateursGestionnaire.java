package ca.vinaitsolution.pci.identite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.identite.application.port.AccesLecture;
import ca.vinaitsolution.pci.identite.application.requete.ListerUtilisateursRequete;
import ca.vinaitsolution.pci.identite.application.vue.UtilisateurVue;

public class ListerUtilisateursGestionnaire {

    private final AccesLecture lecture;

    public ListerUtilisateursGestionnaire(AccesLecture lecture) {
        this.lecture = lecture;
    }

    public Page<UtilisateurVue> traiter(ListerUtilisateursRequete requete) {
        return lecture.utilisateurs(requete.locataire(), requete.pagination());
    }
}
