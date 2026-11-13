package ca.vinaitsolution.pci.incident.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Seuil (nombre de démasquages) et fenêtre en minutes ; une valeur absente est refusée sur son champ. */
public record DefinirSeuilsCommande(LocataireId locataire, Integer seuil, Integer fenetreMinutes) {
}
