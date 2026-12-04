package ca.vinaitsolution.pci.notification.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Avis visibles de l'utilisateur de la requête (ST-32, R-2). */
public record ListerAvisRequete(LocataireId locataire, Acteur lecteur, Pagination pagination) {
}
