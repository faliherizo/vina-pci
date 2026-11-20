package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.requete.ListerSejoursRequete;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;

import java.util.List;

/**
 * Séjours d'un patient dans les installations visibles par l'utilisateur (ST-04, CA-4 : portée MT-07) ; un patient d'un autre
 * tenant n'en a aucun (RLS, liste vide).
 */
public class ListerSejoursGestionnaire {

    private final SejourLecture lecture;
    private final PorteeUtilisateur portee;
    private final TraductionCliniqueGestionnaire traduction;

    public ListerSejoursGestionnaire(SejourLecture lecture, PorteeUtilisateur portee, TraductionCliniqueGestionnaire traduction) {
        this.lecture = lecture;
        this.portee = portee;
        this.traduction = traduction;
    }

    @ReferentielBorne
    public List<SejourVue> traiter(ListerSejoursRequete requete) {
        return traduction.traduire(requete.locataire(), lecture.sejoursDe(requete.locataire(), requete.patient()).stream()
                .filter(sejour -> portee.autorise(PermissionParcours.LIRE.code(), sejour.installationId().toString()))
                .toList());
    }
}
