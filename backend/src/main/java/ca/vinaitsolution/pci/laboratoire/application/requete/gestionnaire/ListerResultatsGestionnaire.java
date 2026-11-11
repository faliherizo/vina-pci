package ca.vinaitsolution.pci.laboratoire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.laboratoire.application.port.LaboratoireLecture;
import ca.vinaitsolution.pci.laboratoire.application.requete.ListerResultatsRequete;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatVue;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;

public class ListerResultatsGestionnaire {

    private final LaboratoireLecture lecture;

    public ListerResultatsGestionnaire(LaboratoireLecture lecture) {
        this.lecture = lecture;
    }

    public Page<ResultatVue> traiter(ListerResultatsRequete requete) {
        return lecture.resultats(requete.locataire(), new PatientRef(requete.patient()), requete.pagination());
    }
}
