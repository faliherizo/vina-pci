package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.ListerSejoursRequete;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.List;
import java.util.UUID;

/**
 * Séjours d'un patient dans les installations visibles par l'utilisateur (ST-04, CA-4 : portée MT-07) ; un patient inconnu du tenant,
 * dont celui d'un autre tenant, est introuvable (404, tests de pénétration du 22 novembre 2026). Les séjours des dossiers qu'il a
 * absorbés s'y ajoutent, chacun avec son dossier d'origine (vue consolidée, ST-38 b).
 */
public class ListerSejoursGestionnaire {

    /**
     * Ports publiés du module patient : existence du dossier et dossiers qu'il réunit (ST-38 b). Classe sans accesseur public : un
     * gestionnaire de requête n'expose que {@code traiter}.
     */
    public static final class Patients {

        private final RepertoirePatients repertoire;
        private final EquivalencesPatients equivalences;

        public Patients(RepertoirePatients repertoire, EquivalencesPatients equivalences) {
            this.repertoire = repertoire;
            this.equivalences = equivalences;
        }
    }

    private final SejourLecture lecture;
    private final PorteeUtilisateur portee;
    private final TraductionCliniqueGestionnaire traduction;
    private final RepertoirePatients patients;
    private final EquivalencesPatients equivalences;

    public ListerSejoursGestionnaire(SejourLecture lecture, PorteeUtilisateur portee, TraductionCliniqueGestionnaire traduction,
                                     Patients patients) {
        this.lecture = lecture;
        this.portee = portee;
        this.traduction = traduction;
        this.patients = patients.repertoire;
        this.equivalences = patients.equivalences;
    }

    @ReferentielBorne
    public List<SejourVue> traiter(ListerSejoursRequete requete) {
        if (!patients.existe(requete.locataire(), requete.patient().valeur().toString())) {
            throw new PatientInconnu();
        }
        return traduction.traduire(requete.locataire(), lecture.sejoursDe(requete.locataire(), dossiers(requete)).stream()
                .filter(sejour -> portee.autorise(PermissionParcours.LIRE.code(), sejour.installationId().toString()))
                .toList());
    }

    private List<PatientRef> dossiers(ListerSejoursRequete requete) {
        return equivalences.dossiersReunis(requete.locataire(), requete.patient().valeur().toString()).stream()
                .map(dossier -> new PatientRef(UUID.fromString(dossier))).toList();
    }
}
