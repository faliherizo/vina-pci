package ca.vinaitsolution.pci.evenement.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.vue.SaisieEvenementVue;

import java.util.UUID;

public record SaisirEvenementCommande(LocataireId locataire, UUID patient, SaisieEvenementVue saisie, Acteur auteur) {
}
