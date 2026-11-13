package ca.vinaitsolution.pci.incident.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.incident.application.vue.RapportVue;

import java.util.UUID;

public record CloreEvenementCommande(LocataireId locataire, UUID evenement, RapportVue rapport) {
}
