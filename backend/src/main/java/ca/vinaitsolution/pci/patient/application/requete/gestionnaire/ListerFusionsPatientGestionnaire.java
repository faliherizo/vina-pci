package ca.vinaitsolution.pci.patient.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.patient.application.port.FusionLecture;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.requete.ListerFusionsPatientRequete;
import ca.vinaitsolution.pci.patient.application.vue.FusionVue;
import ca.vinaitsolution.pci.patient.domaine.exception.PatientIntrouvable;

import java.util.List;

/** Fusions d'un patient du tenant ; patient absent ou d'un autre tenant : 404. */
public class ListerFusionsPatientGestionnaire {

    private final PatientLecture patients;
    private final FusionLecture fusions;

    public ListerFusionsPatientGestionnaire(PatientLecture patients, FusionLecture fusions) {
        this.patients = patients;
        this.fusions = fusions;
    }

    @ReferentielBorne
    public List<FusionVue> traiter(ListerFusionsPatientRequete requete) {
        if (patients.consulter(requete.locataire(), requete.patient()).isEmpty()) {
            throw new PatientIntrouvable();
        }
        return fusions.fusionsDe(requete.locataire(), requete.patient());
    }
}
