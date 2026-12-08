package ca.vinaitsolution.pci.parcours.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.RecevoirRendezVousCommande;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.RecevoirRendezVousGestionnaire;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import org.springframework.stereotype.Component;

/** Implémente le port publié en déléguant au cas d'utilisation de réception des rendez-vous (ST-51). */
@Component
public class EnregistrementRendezVousAdaptateur implements EnregistrementRendezVous {

    private final RecevoirRendezVousGestionnaire reception;

    public EnregistrementRendezVousAdaptateur(RecevoirRendezVousGestionnaire reception) {
        this.reception = reception;
    }

    @Override
    public boolean recevoir(LocataireId locataire, RendezVousRecuVue rendezVous) {
        return reception.traiter(new RecevoirRendezVousCommande(locataire, rendezVous));
    }
}
