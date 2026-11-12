package ca.vinaitsolution.pci.notification.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerNotificationsRequete(LocataireId locataire, Pagination pagination) {
}
