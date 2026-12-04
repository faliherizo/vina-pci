package ca.vinaitsolution.pci.notification.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Paramètres des notifications du tenant (ST-32, R-5). */
public record LireParametresNotificationRequete(LocataireId locataire) {
}
