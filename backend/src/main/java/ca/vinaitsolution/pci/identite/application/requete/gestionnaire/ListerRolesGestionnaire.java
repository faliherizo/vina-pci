package ca.vinaitsolution.pci.identite.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.identite.application.port.AccesLecture;
import ca.vinaitsolution.pci.identite.application.requete.ListerRolesRequete;
import ca.vinaitsolution.pci.identite.application.vue.RoleVue;

import java.util.List;

public class ListerRolesGestionnaire {

    private final AccesLecture lecture;

    public ListerRolesGestionnaire(AccesLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<RoleVue> traiter(ListerRolesRequete requete) {
        return lecture.roles(requete.locataire());
    }
}
