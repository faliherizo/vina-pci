package ca.vinaitsolution.pci.notification.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Active ou désactive le canal courriel du tenant (ST-32, R-5). */
public record DefinirParametresNotificationCommande(LocataireId locataire, boolean estCourrielActif) {
}
