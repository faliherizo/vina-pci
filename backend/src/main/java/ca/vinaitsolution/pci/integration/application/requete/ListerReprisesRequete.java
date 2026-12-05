package ca.vinaitsolution.pci.integration.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Rapports des reprises du tenant (ST-47). */
public record ListerReprisesRequete(LocataireId locataire, Pagination pagination) {
}
