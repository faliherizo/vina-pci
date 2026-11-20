package ca.vinaitsolution.pci.retention.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Demandes de disposition du tenant. */
public record ListerDispositionsRequete(LocataireId locataire, Pagination pagination) {
}
