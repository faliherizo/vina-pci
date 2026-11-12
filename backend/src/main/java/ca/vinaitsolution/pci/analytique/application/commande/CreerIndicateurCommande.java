package ca.vinaitsolution.pci.analytique.application.commande;

import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record CreerIndicateurCommande(LocataireId locataire, SaisieIndicateurVue saisie, Acteur auteur) {
}
