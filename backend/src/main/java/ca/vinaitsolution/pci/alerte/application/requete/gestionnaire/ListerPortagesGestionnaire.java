package ca.vinaitsolution.pci.alerte.application.requete.gestionnaire;

import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.requete.ListerPortagesRequete;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.application.pagination.Page;

/** Portages d'un patient (ST-05, règle 1) : portés par le patient, ils ne dépendent d'aucune installation. */
public class ListerPortagesGestionnaire {

    private final AlerteLecture lecture;
    private final RepertoirePatients patients;

    public ListerPortagesGestionnaire(AlerteLecture lecture, RepertoirePatients patients) {
        this.lecture = lecture;
        this.patients = patients;
    }

    public Page<PortageVue> traiter(ListerPortagesRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().toString())) {
            throw new PatientInconnu();
        }
        return lecture.portages(requete.locataire(), new PatientRef(requete.patient()), requete.pagination());
    }
}
