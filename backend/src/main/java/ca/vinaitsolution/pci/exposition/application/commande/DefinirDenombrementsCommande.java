package ca.vinaitsolution.pci.exposition.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.DenombrementVue;

import java.util.List;

public record DefinirDenombrementsCommande(LocataireId locataire, List<DenombrementVue> denombrements) {

    public DefinirDenombrementsCommande {
        denombrements = List.copyOf(denombrements);
    }
}
