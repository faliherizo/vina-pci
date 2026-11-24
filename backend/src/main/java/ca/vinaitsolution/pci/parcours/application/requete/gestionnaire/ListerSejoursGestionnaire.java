package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.ListerSejoursRequete;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.List;

/**
 * Séjours d'un patient dans les installations visibles par l'utilisateur (ST-04, CA-4 : portée MT-07) ; un patient inconnu du tenant,
 * dont celui d'un autre tenant, est introuvable (404, tests de pénétration du 22 novembre 2026).
 */
public class ListerSejoursGestionnaire {

    private final SejourLecture lecture;
    private final PorteeUtilisateur portee;
    private final TraductionCliniqueGestionnaire traduction;
    private final RepertoirePatients patients;

    public ListerSejoursGestionnaire(SejourLecture lecture, PorteeUtilisateur portee, TraductionCliniqueGestionnaire traduction,
                                     RepertoirePatients patients) {
        this.lecture = lecture;
        this.portee = portee;
        this.traduction = traduction;
        this.patients = patients;
    }

    @ReferentielBorne
    public List<SejourVue> traiter(ListerSejoursRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().valeur().toString())) {
            throw new PatientInconnu();
        }
        return traduction.traduire(requete.locataire(), lecture.sejoursDe(requete.locataire(), requete.patient()).stream()
                .filter(sejour -> portee.autorise(PermissionParcours.LIRE.code(), sejour.installationId().toString()))
                .toList());
    }
}
