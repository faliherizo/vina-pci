package ca.vinaitsolution.pci.exposition.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;

/** Expositions d'un patient (ST-03 bis, CA-1), paginées ; portées par le patient comme ses portages (ST-05). */
public class ListerExpositionsGestionnaire {

    private final ExpositionLecture lecture;

    public ListerExpositionsGestionnaire(ExpositionLecture lecture) {
        this.lecture = lecture;
    }

    public Page<ExpositionVue> traiter(ListerExpositionsRequete requete) {
        return lecture.duPatient(requete.locataire(), new PatientRef(requete.patient()), requete.pagination());
    }
}
