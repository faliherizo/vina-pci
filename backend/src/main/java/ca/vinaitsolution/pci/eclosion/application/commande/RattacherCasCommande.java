package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieRattachementVue;

import java.util.UUID;

public record RattacherCasCommande(LocataireId locataire, UUID eclosion, SaisieRattachementVue saisie, Acteur auteur) {
}
