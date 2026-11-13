package ca.vinaitsolution.pci.incident.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.incident.application.vue.RubriquesVue;

import java.util.UUID;

public record CompleterRubriquesCommande(LocataireId locataire, UUID evenement, RubriquesVue rubriques) {
}
