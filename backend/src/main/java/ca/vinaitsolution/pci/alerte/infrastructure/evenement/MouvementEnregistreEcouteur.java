package ca.vinaitsolution.pci.alerte.infrastructure.evenement;

import ca.vinaitsolution.pci.alerte.application.commande.EmettreAlertesCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.EmettreAlertesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.MouvementVue;
import ca.vinaitsolution.pci.parcours.domaine.evenement.MouvementEnregistre;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Émet les alertes porteur à chaque admission ou transfert, de façon synchrone dans l'unité de travail du message ADT (ADR de
 * ST-05) : une erreur ici place le message en exception, la source le renvoie ; aucune alerte n'est perdue.
 */
@Component
public class MouvementEnregistreEcouteur {

    private final EmettreAlertesGestionnaire emission;

    public MouvementEnregistreEcouteur(EmettreAlertesGestionnaire emission) {
        this.emission = emission;
    }

    @EventListener
    public void emettre(MouvementEnregistre evenement) {
        emission.traiter(new EmettreAlertesCommande(evenement.locataire(), new MouvementVue(evenement.sujet().patient(),
                evenement.sujet().sejour(), evenement.sujet().installation(), evenement.nature(), evenement.moment())));
    }
}
