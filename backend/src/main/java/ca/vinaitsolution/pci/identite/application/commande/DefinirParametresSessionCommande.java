package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Délai d'inactivité saisi par l'administrateur des accès, en minutes. */
public record DefinirParametresSessionCommande(LocataireId locataire, Integer inactiviteMinutes) {
}
