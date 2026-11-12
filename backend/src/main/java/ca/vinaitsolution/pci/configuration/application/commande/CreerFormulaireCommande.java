package ca.vinaitsolution.pci.configuration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.vue.SaisieFormulaireVue;


public record CreerFormulaireCommande(LocataireId locataire, SaisieFormulaireVue saisie, Acteur auteur) {
}
