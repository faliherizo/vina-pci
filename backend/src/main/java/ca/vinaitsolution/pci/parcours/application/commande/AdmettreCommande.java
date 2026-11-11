package ca.vinaitsolution.pci.parcours.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;

public record AdmettreCommande(LocataireId locataire, AdmissionVue admission) {
}
