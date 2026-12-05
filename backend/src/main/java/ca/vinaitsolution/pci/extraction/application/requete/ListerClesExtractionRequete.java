package ca.vinaitsolution.pci.extraction.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerClesExtractionRequete(LocataireId locataire, Acteur proprietaire, Pagination pagination) {
}
