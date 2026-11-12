package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;

import java.util.List;
import java.util.UUID;

public record RedigerVersionCommande(LocataireId locataire, UUID definition, List<CritereSaisiVue> criteres, Acteur auteur) {

    public RedigerVersionCommande {
        criteres = List.copyOf(criteres);
    }
}
