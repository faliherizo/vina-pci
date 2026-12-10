package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.requete.ListerLocatairesRequete;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;

public class ListerLocatairesGestionnaire {

    private final LocataireLecture lecture;

    public ListerLocatairesGestionnaire(LocataireLecture lecture) {
        this.lecture = lecture;
    }

    public Page<LocataireVue> traiter(ListerLocatairesRequete requete) {
        return lecture.lister(requete.pagination(), requete.criteres());
    }
}
