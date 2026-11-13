package ca.vinaitsolution.pci.incident.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerEvenementsSecuriteRequete(LocataireId locataire, Pagination pagination) {
}
