package ca.vinaitsolution.pci.mortalite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.vue.SaisieDecesVue;

import java.util.UUID;

public record DeclarerDecesCommande(LocataireId locataire, UUID patient, SaisieDecesVue saisie, Acteur auteur) {
}
