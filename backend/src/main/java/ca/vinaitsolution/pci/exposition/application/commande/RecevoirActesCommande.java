package ca.vinaitsolution.pci.exposition.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;

import java.util.Objects;

/** Actes transmis par un système source à transformer en expositions (ST-46). */
public record RecevoirActesCommande(LocataireId locataire, ActesRecusVue actes) {

    public RecevoirActesCommande {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(actes, "actes");
    }
}
