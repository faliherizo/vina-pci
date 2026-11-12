package ca.vinaitsolution.pci.notification.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record PreparerNotificationsCommande(LocataireId locataire, String type) {
}
