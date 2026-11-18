package ca.vinaitsolution.pci.integration.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Rapports des lots de migration du tenant (ST-10). */
public record ListerLotsMigrationRequete(LocataireId locataire, Pagination pagination) {
}
