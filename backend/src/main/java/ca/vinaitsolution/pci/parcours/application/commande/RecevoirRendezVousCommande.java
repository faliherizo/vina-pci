package ca.vinaitsolution.pci.parcours.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;

import java.util.Objects;

/** Rendez-vous reçu d'un système source pour ce tenant (ST-51). */
public record RecevoirRendezVousCommande(LocataireId locataire, RendezVousRecuVue rendezVous) {

    public RecevoirRendezVousCommande {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(rendezVous, "rendezVous");
    }
}
