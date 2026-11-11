package ca.vinaitsolution.pci.identite.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerUtilisateursRequete(LocataireId locataire, Pagination pagination) {
}
