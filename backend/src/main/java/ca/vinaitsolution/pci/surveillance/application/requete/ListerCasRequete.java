package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerCasRequete(LocataireId locataire, Pagination pagination) {
}
