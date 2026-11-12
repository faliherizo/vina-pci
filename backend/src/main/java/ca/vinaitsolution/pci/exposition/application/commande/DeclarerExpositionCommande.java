package ca.vinaitsolution.pci.exposition.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.SaisieExpositionVue;

import java.util.UUID;

public record DeclarerExpositionCommande(LocataireId locataire, UUID patient, SaisieExpositionVue saisie, Acteur auteur) {
}
