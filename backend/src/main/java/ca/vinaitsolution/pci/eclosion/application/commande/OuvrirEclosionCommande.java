package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisiePerimetreVue;

public record OuvrirEclosionCommande(LocataireId locataire, SaisieEclosionVue saisie, SaisiePerimetreVue perimetre, Acteur auteur) {
}
