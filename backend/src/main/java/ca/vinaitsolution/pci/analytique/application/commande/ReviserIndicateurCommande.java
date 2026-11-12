package ca.vinaitsolution.pci.analytique.application.commande;

import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record ReviserIndicateurCommande(LocataireId locataire, UUID indicateur, SaisieFormuleVue formule, Acteur auteur) {
}
