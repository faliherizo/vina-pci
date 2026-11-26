package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.locataire.application.port.OrganisationLecture;
import ca.vinaitsolution.pci.locataire.application.requete.ListerOrganisationsRequete;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationListeeVue;

import java.util.List;

/** Organisations proposées au choix avant la connexion (MT-12 b) ; une organisation masquée n'y figure jamais. */
public class ListerOrganisationsGestionnaire {

    private final OrganisationLecture lecture;

    public ListerOrganisationsGestionnaire(OrganisationLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<OrganisationListeeVue> traiter(ListerOrganisationsRequete requete) {
        return lecture.visibles();
    }
}
