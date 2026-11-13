package ca.vinaitsolution.pci.transmission.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerTransmissionsRequete(LocataireId locataire, Pagination pagination) {
}
