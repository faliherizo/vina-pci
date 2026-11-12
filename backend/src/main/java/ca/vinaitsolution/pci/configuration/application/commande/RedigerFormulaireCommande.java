package ca.vinaitsolution.pci.configuration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.vue.SaisieChampVue;

import java.util.List;
import java.util.UUID;

public record RedigerFormulaireCommande(LocataireId locataire, UUID formulaire, List<SaisieChampVue> champs, Acteur auteur) {
}
