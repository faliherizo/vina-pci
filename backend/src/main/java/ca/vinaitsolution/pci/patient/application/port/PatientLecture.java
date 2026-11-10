package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Optional;

/** Projections des patients du tenant. */
public interface PatientLecture {

    Optional<PatientVue> consulter(LocataireId locataire, PatientId patient);

    Page<PatientResumeVue> rechercher(LocataireId locataire, CriteresLecturePatients criteres);
}
