package ca.vinaitsolution.pci.integration.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerExceptionsRequete(LocataireId locataire, Pagination pagination) {
}
