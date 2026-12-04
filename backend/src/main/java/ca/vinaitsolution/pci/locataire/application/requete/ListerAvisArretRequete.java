package ca.vinaitsolution.pci.locataire.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

/** Avis d'arrêt de la plateforme, page par page (ST-41). */
public record ListerAvisArretRequete(Pagination pagination) {
}
