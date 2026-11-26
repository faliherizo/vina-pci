package ca.vinaitsolution.pci.exposition.application.requete.gestionnaire;

import ca.vinaitsolution.pci.exposition.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;

/** Expositions d'un patient (ST-03 bis, CA-1), paginées ; portées par le patient comme ses portages (ST-05). */
public class ListerExpositionsGestionnaire {

    private final ExpositionLecture lecture;
    private final RepertoirePatients patients;

    public ListerExpositionsGestionnaire(ExpositionLecture lecture, RepertoirePatients patients) {
        this.lecture = lecture;
        this.patients = patients;
    }

    public Page<ExpositionVue> traiter(ListerExpositionsRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().toString())) {
            throw new PatientInconnu();
        }
        return lecture.duPatient(requete.locataire(), new PatientRef(requete.patient()), requete.pagination());
    }
}
