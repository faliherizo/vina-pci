package ca.vinaitsolution.pci.retention.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerPurgesRequete(LocataireId locataire, Pagination pagination) {
}
