package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.locataire.application.port.OrganisationLecture;
import ca.vinaitsolution.pci.locataire.application.requete.LireOrganisationRequete;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;

import java.util.Optional;

/** Organisation par son code (lien direct) ; un code mal formé est simplement introuvable (MT-12, règle 7). */
public class LireOrganisationGestionnaire {

    private final OrganisationLecture lecture;

    public LireOrganisationGestionnaire(OrganisationLecture lecture) {
        this.lecture = lecture;
    }

    public Optional<OrganisationVue> traiter(LireOrganisationRequete requete) {
        try {
            return lecture.parCode(new CodeLocataire(requete.code()));
        } catch (ValidationEchouee codeMalForme) {
            return Optional.empty();
        }
    }
}
