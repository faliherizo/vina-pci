package ca.vinaitsolution.pci.portabilite.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerExportsRequete(LocataireId locataire, Pagination pagination) {
}
