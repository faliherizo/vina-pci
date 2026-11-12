package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.RegleSignalVue;

import java.util.List;

public record DefinirReglesSignalCommande(LocataireId locataire, List<RegleSignalVue> regles) {

    public DefinirReglesSignalCommande {
        regles = List.copyOf(regles);
    }
}
