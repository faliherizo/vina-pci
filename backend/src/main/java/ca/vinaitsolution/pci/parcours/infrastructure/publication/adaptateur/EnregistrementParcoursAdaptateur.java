package ca.vinaitsolution.pci.parcours.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.AdmettreCommande;
import ca.vinaitsolution.pci.parcours.application.commande.PasserCommande;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AdmettreGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.PasserGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementParcours;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;
import org.springframework.stereotype.Component;

/** Implémente le port publié en déléguant aux cas d'utilisation du module. */
@Component
public class EnregistrementParcoursAdaptateur implements EnregistrementParcours {

    private final AdmettreGestionnaire admission;
    private final PasserGestionnaire passage;

    public EnregistrementParcoursAdaptateur(AdmettreGestionnaire admission, PasserGestionnaire passage) {
        this.admission = admission;
        this.passage = passage;
    }

    @Override
    public void admettre(LocataireId locataire, AdmissionVue admise) {
        admission.traiter(new AdmettreCommande(locataire, admise));
    }

    @Override
    public void passer(LocataireId locataire, PassageVue passe) {
        passage.traiter(new PasserCommande(locataire, passe));
    }
}
