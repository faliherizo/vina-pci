package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerDefinitionsRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;

import java.util.List;

public class ListerDefinitionsGestionnaire {

    private final SurveillanceLecture lecture;

    public ListerDefinitionsGestionnaire(SurveillanceLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<DefinitionVue> traiter(ListerDefinitionsRequete requete) {
        return lecture.definitions(requete.locataire());
    }
}
