package ca.vinaitsolution.pci.eclosion.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisiePerimetreVue;

import java.util.UUID;

public record AjusterEclosionCommande(LocataireId locataire, UUID eclosion, SaisiePerimetreVue perimetre) {
}
