package ca.vinaitsolution.pci.integration.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.application.requete.ListerConnecteursRequete;
import ca.vinaitsolution.pci.integration.application.vue.ConnecteurVue;

import java.util.List;

public class ListerConnecteursGestionnaire {

    private final IntegrationLecture lecture;

    public ListerConnecteursGestionnaire(IntegrationLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<ConnecteurVue> traiter(ListerConnecteursRequete requete) {
        return lecture.connecteurs(requete.locataire());
    }
}
