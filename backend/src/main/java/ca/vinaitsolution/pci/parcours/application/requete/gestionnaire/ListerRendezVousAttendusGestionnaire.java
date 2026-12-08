package ca.vinaitsolution.pci.parcours.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.application.requete.ListerRendezVousAttendusRequete;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PermissionParcours;

/**
 * Porteurs attendus en clinique (ST-51, CA-8) : rendez-vous signalés à partir d'aujourd'hui (horloge), limités aux installations où
 * la personne détient {@code parcours.lire} (MT-07).
 */
public class ListerRendezVousAttendusGestionnaire {

    private final RendezVousLecture lecture;
    private final PorteeUtilisateur portee;
    private final Horloge horloge;

    public ListerRendezVousAttendusGestionnaire(RendezVousLecture lecture, PorteeUtilisateur portee, Horloge horloge) {
        this.lecture = lecture;
        this.portee = portee;
        this.horloge = horloge;
    }

    public Page<RendezVousAttenduVue> traiter(ListerRendezVousAttendusRequete requete) {
        return lecture.attendus(requete.locataire(), new CriteresRendezVousAttendus(horloge.aujourdhui(),
                portee.installationsAutorisees(PermissionParcours.LIRE.code()), requete.pagination()));
    }
}
