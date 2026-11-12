package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.surveillance.application.vue.SaisieCasVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record CorrigerCasCommande(LocataireId locataire, UUID cas, int version, SaisieCasVue saisie) {
}
