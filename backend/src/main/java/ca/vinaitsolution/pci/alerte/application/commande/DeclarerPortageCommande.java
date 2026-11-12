package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record DeclarerPortageCommande(LocataireId locataire, UUID patient, SaisiePortageVue saisie, Acteur auteur) {
}
