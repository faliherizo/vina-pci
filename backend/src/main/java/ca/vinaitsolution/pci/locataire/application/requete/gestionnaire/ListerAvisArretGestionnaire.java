package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.application.requete.ListerAvisArretRequete;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;

/** Avis d'arrêt de la plateforme pour la console (ST-41). */
public class ListerAvisArretGestionnaire {

    private final AvisArretLecture lecture;

    public ListerAvisArretGestionnaire(AvisArretLecture lecture) {
        this.lecture = lecture;
    }

    public Page<AvisArretVue> traiter(ListerAvisArretRequete requete) {
        return lecture.lister(requete.pagination());
    }
}
